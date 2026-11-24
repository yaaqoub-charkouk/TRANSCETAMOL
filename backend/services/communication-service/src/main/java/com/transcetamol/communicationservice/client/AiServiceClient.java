    package com.transcetamol.communicationservice.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.transcetamol.communicationservice.config.ChatProperties;
import com.transcetamol.communicationservice.exception.ChatException;
import io.netty.channel.ChannelOption;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;

import java.util.List;
import java.util.UUID;


@Component
public class AiServiceClient {
    private final ChatProperties properties;
    private final WebClient client;

    public record HistoryEntry(String senderType, String content) {}
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatRequest(String message, List<HistoryEntry> history, UUID patientId) {}

    public AiServiceClient(ChatProperties properties) {
        this.properties = properties;
        var http = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, Math.toIntExact(properties.getConnectTimeout().toMillis()));
        client = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(http))
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(256 * 1024))
                .build();
    }

    public Flux<String> reply(ChatRequest request, String token) {
        return Flux.defer(() -> {
            if (properties.getAiServiceUri().isBlank()) {
                return Flux.error(ChatException.unavailable("AI Service"));
            }
            return client.post()
                    .uri(properties.getAiServiceUri().replaceAll("/+$", "") + "/api/ai/chat")
                    .headers(headers -> headers.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.TEXT_EVENT_STREAM)
                    .bodyValue(request)
                    .exchangeToFlux(response -> {
                        if (!response.statusCode().is2xxSuccessful()) {
                            return response.createException().flatMapMany(Flux::error);
                        }
                        if (!response.headers().contentType().map(MediaType.TEXT_EVENT_STREAM::isCompatibleWith).orElse(false)) {
                            return response.releaseBody().thenMany(Flux.error(ChatException.unavailable("AI Service")));
                        }
                        return response.bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {});
                    })
                    .filter(event -> event.data() != null)
                    .map(ServerSentEvent::data)
                    .timeout(properties.getAiIdleTimeout());
        });
    }
}
