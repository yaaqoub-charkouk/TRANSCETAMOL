package com.transcetamol.communicationservice.client;

import com.transcetamol.communicationservice.config.ChatProperties;
import com.transcetamol.communicationservice.dto.ChatDtos.MessageResponse;
import com.transcetamol.communicationservice.exception.ChatException;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;


@Component
public class AiServiceClient {
    private final ChatProperties properties;
    private final RestClient client;

    public record AiRequest(UUID conversationId, UUID messageId, UUID patientId, String content) {}
    public record AiResponse(String content) {}

    public AiServiceClient(ChatProperties properties) {
        this.properties = properties;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getConnectTimeout());
        factory.setReadTimeout(properties.getReadTimeout());
        client = RestClient.builder().requestFactory(factory).build();
    }

    public String reply(MessageResponse message) {
        if (properties.getAiEndpoint().isBlank()) {
            throw ChatException.unavailable("AI Service");
        }
        try {
            var request = client.post()
                    .uri(properties.getAiEndpoint())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Idempotency-Key", message.id().toString());
            if (!properties.getAiServiceToken().isBlank()) {
                request.header("Authorization", "Bearer " + properties.getAiServiceToken());
            }

            var body = new AiRequest(message.conversationId(), message.id(), message.senderId(), message.content());
            AiResponse response = request.body(body).retrieve().body(AiResponse.class);
            if (response == null || response.content() == null || response.content().isBlank() || response.content().length() > 10000) {
                throw ChatException.unavailable("AI Service");
            }
            return response.content();
        } catch (RestClientException e) {
            throw ChatException.unavailable("AI Service");
        }
    }
}
