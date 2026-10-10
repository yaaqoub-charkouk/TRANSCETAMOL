package com.transcetamol.userservice.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transcetamol.userservice.exception.PhoneVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.util.LinkedHashMap;

@Component
public class TraccarSmsClient {
    private final String url;
    private final String authorization;
    private final ObjectMapper mapper;
    @Value("${phone-verification.sim-slot:-1}")
    private int simSlot = -1;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).followRedirects(HttpClient.Redirect.NEVER).build();

    public TraccarSmsClient(@Value("${phone-verification.traccar-url:}") String url,
                            @Value("${phone-verification.authorization:}") String authorization,
                            ObjectMapper mapper) {
        this.url = url;
        this.authorization = authorization;
        this.mapper = mapper;
    }

    public void send(String phone, String code) {
        if (url.isBlank() || authorization.isBlank()) throw unavailable();
        if (simSlot < -1 || simSlot > 1) throw unavailable();
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("to", phone);
            String displayedCode = code.substring(0, 2) + " " + code.substring(2, 4) + " " + code.substring(4, 6);
            payload.put("message", "Transcetamol: " + displayedCode);
            if (simSlot >= 0) payload.put("slot", simSlot);
            var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8))
                    .header("Authorization", authorization)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
                    .build();
            var response = client.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) throw unavailable();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw unavailable();
        } catch (Exception ex) {
            throw unavailable();
        }
    }

    private PhoneVerificationException unavailable() {
        return new PhoneVerificationException(HttpStatus.SERVICE_UNAVAILABLE, "SMS_UNAVAILABLE",
                "SMS gateway unavailable. Check the phone connection and backend gateway configuration.");
    }
}
