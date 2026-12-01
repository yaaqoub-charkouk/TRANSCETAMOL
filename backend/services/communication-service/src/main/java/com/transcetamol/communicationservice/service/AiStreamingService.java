package com.transcetamol.communicationservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transcetamol.communicationservice.client.AiServiceClient;
import com.transcetamol.communicationservice.config.ChatProperties;
import com.transcetamol.communicationservice.dto.ChatDtos.CancelAiRequest;
import com.transcetamol.communicationservice.dto.ChatDtos.SendMessageRequest;
import com.transcetamol.communicationservice.exception.ChatException;
import com.transcetamol.communicationservice.models.AiChatRequest.Status;
import com.transcetamol.communicationservice.security.ChatActor;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import reactor.core.Disposable;
import reactor.core.Disposables;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiStreamingService {
    private static final byte[] LOCAL_ERROR = ("{\"type\":\"error\",\"text\":\"Unable to complete the response.\","
            + "\"code\":\"AI_REQUEST_FAILED\"}").getBytes(StandardCharsets.UTF_8);
    private final AiServiceClient ai;
    private final AiMessageService store;
    private final ChatProperties properties;
    private final SimpMessagingTemplate messaging;
    private final ObjectMapper mapper;
    private final Map<UUID, Running> running = new ConcurrentHashMap<>();

    private static final class Running {
        final ChatActor actor;
        final SendMessageRequest input;
        final String sessionId;
        final Disposable.Swap subscription = Disposables.swap();
        final StringBuilder answer = new StringBuilder();
        volatile boolean cancelled;
        boolean terminal;
        boolean prepared;
        Running(ChatActor actor, SendMessageRequest input, String sessionId) {
            this.actor = actor;
            this.input = input;
            this.sessionId = sessionId;
        }
    }

    public void start(JwtAuthenticationToken authentication, String sessionId, SendMessageRequest input) {
        var actor = ChatActor.from(authentication);
        requireSingleAiRole(authentication);
        if (input.requestId() == null) {
            throw new ChatException(HttpStatus.BAD_REQUEST,
                    "REQUEST_ID_REQUIRED", "AI messages require a requestId UUID");
        }
        var handle = new Running(actor, input, sessionId);
        if (running.putIfAbsent(input.requestId(), handle) != null) {
            throw new ChatException(HttpStatus.CONFLICT, "AI_REQUEST_EXISTS", "This request is already running");
        }
        try {
            AiServiceClient.ChatRequest body;
            synchronized (handle) {
                if (handle.cancelled) return;
                body = store.prepare(actor, input, authentication.getToken().getExpiresAt());
                handle.prepared = true;
            }
            Duration lifetime = Duration.between(Instant.now(), authentication.getToken().getExpiresAt());
            if (lifetime.compareTo(properties.getAiMaxDuration()) > 0) lifetime = properties.getAiMaxDuration();
            if (lifetime.isNegative() || lifetime.isZero()) throw ChatException.forbidden();
            if (handle.cancelled) return;
            var deadline = Mono.delay(lifetime);
            handle.subscription.update(Flux.defer(() -> ai.reply(body, authentication.getToken().getTokenValue()))
                    .takeUntilOther(deadline)
                    .publishOn(Schedulers.boundedElastic(), 1)
                    .map(raw -> process(handle, raw))
                    .takeUntil(ignored -> handle.terminal)
                    .concatWith(Flux.defer(() -> handle.terminal ? Flux.empty()
                            : Flux.error(new IllegalStateException("AI stream ended without a terminal event"))))
                    .doFinally(signal -> {
                        running.remove(input.requestId(), handle);
                        cleanup(handle, handle.cancelled ? Status.CANCELLED : Status.FAILED);
                    })
                    .subscribe(raw -> {
                        if (!handle.cancelled) forward(handle, raw.getBytes(StandardCharsets.UTF_8), null, null);
                    }, failure -> {
                        if (!handle.cancelled) forwardError(handle, failure);
                    }));
        } catch (RuntimeException failure) {
            running.remove(input.requestId(), handle);
            cleanup(handle, Status.FAILED);
            throw failure;
        }
    }

    private void requireSingleAiRole(JwtAuthenticationToken authentication) {
        Object claim = authentication.getToken().getClaim("realm_access");
        if (!(claim instanceof Map<?, ?> access) || !(access.get("roles") instanceof java.util.List<?> roles)) {
            throw new ChatException(HttpStatus.FORBIDDEN, "AI_ROLE_INVALID", "AI chat requires one patient or doctor application role");
        }
        var applicationRoles = Set.of("PATIENT", "DOCTOR", "SECRETARY", "RESPONSIBLE", "ADMIN");
        var selected = applicationRoles.stream().filter(roles::contains).toList();
        if (selected.size() != 1 || !Set.of("PATIENT", "DOCTOR").contains(selected.getFirst())) {
            throw new ChatException(HttpStatus.FORBIDDEN, "AI_ROLE_INVALID", "AI chat requires exactly one patient or doctor application role");
        }
    }

    private String process(Running handle, String raw) {
        synchronized (handle) {
            if (handle.cancelled) throw new IllegalStateException("AI request cancelled");
            try {
                var event = mapper.readTree(raw);
                String type = event.path("type").asText();
                switch (type) {
                    case "chunk" -> {
                        if (!event.path("text").isTextual()) throw new IllegalStateException("Invalid AI chunk");
                        String text = event.get("text").asText();
                        if ((long) handle.answer.length() + text.length() > properties.getAiMaxAnswerCharacters()) throw new IllegalStateException("AI answer too long");
                        handle.answer.append(text);
                    }
                    case "sources" -> {
                        if (!event.path("text").isTextual()) throw new IllegalStateException("Invalid AI sources");
                    }
                    case "done" -> {
                        store.complete(handle.actor, handle.input.conversationId(), handle.input.requestId(), handle.answer.toString());
                        handle.terminal = true;
                    }
                    case "error" -> handle.terminal = true;
                    default -> throw new IllegalStateException("Unknown AI event type");
                }
                return raw;
            } catch (java.io.IOException failure) {
                throw new IllegalStateException("Invalid AI event", failure);
            }
        }
    }

    public void cancel(ChatActor actor, CancelAiRequest input) {
        var handle = running.get(input.requestId());
        if (handle != null && (!handle.actor.userId().equals(actor.userId())
                || !handle.input.conversationId().equals(input.conversationId()))) throw ChatException.notFound();
        if (handle != null) {
            cancel(handle);
        } else {
            store.stop(actor, input.conversationId(), input.requestId(), Status.CANCELLED);
        }
    }

    private void cancel(Running handle) {
        handle.cancelled = true;
        handle.subscription.dispose();
        running.remove(handle.input.requestId(), handle);
        cleanup(handle, Status.CANCELLED);
    }

    private void cleanup(Running handle, Status status) {
        Schedulers.boundedElastic().schedule(() -> {
            synchronized (handle) {
                if (!handle.prepared) return;
                try {
                    store.stop(handle.actor, handle.input.conversationId(), handle.input.requestId(), status);
                } catch (RuntimeException failure) {
                    // If cleanup cannot reach the database, the request lease still bounds its lifetime.
                    log.debug("AI request cleanup could not update request {}", handle.input.requestId());
                }
            }
        });
    }

    @EventListener
    public void disconnected(SessionDisconnectEvent event) {
        running.values().stream().filter(handle -> event.getSessionId().equals(handle.sessionId)).forEach(this::cancel);
    }

    @PreDestroy
    public void shutdown() {
        running.values().forEach(this::cancel);
    }

    private void forwardError(Running handle, Throwable failure) {
        if (failure instanceof WebClientResponseException upstream && upstream.getResponseBodyAsByteArray().length > 0) {
            forward(handle, upstream.getResponseBodyAsByteArray(), upstream.getHeaders(), upstream.getStatusCode().value());
        } else {
            log.warn("AI stream failed for request {} ({})", handle.input.requestId(), failure.getClass().getSimpleName());
            forward(handle, LOCAL_ERROR, null, null);
        }
    }

    private void forward(Running handle, byte[] body, HttpHeaders upstream, Integer status) {
        var headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setContentType(upstream != null && upstream.getContentType() != null
                ? upstream.getContentType() : MediaType.APPLICATION_JSON);
        if (upstream != null) {
            var excluded = new HashSet<>(Set.of("connection", "keep-alive", "transfer-encoding", "content-length",
                    "te", "trailer", "upgrade", "proxy-authenticate", "proxy-authorization", "set-cookie", "authorization",
                    "content-encoding", "destination", "subscription", "message-id", "receipt", "request-id", "conversation-id"));
            upstream.getOrEmpty("Connection").forEach(value -> {
                for (String name : value.split(",")) excluded.add(name.trim().toLowerCase(Locale.ROOT));
            });
            upstream.forEach((name, values) -> {
                if (!excluded.contains(name.toLowerCase(Locale.ROOT))) values.forEach(value -> headers.addNativeHeader(name, value));
            });
        }
        headers.setNativeHeader("request-id", handle.input.requestId().toString());
        headers.setNativeHeader("conversation-id", handle.input.conversationId().toString());
        if (status != null) headers.setNativeHeader("ai-http-status", status.toString());
        messaging.send("/topic/conversations/" + handle.input.conversationId(), MessageBuilder.createMessage(body, headers.getMessageHeaders()));
    }
}
