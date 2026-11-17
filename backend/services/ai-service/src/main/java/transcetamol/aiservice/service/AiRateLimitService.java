package transcetamol.aiservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;




@Service
public class AiRateLimitService {

    @Value("${app.ai.rate-limit.max-requests}")
    private int maxRequests;

    @Value("${app.ai.rate-limit.window}")
    private Duration windowDuration;

    private final Map<String, RequestWindow> windows = new HashMap<>();

    private record RequestWindow(
            int count,
            Instant expiresAt
    ) {}



    public synchronized boolean allowRequest(String userId) {
        Instant now = Instant.now();

        // remove expired windows
        windows.entrySet().removeIf(entry ->
                !entry.getValue().expiresAt().isAfter(now)
        );

        RequestWindow current = windows.get(userId);

        // first request --> new window
        if (current == null) {
            windows.put(
                    userId,
                    new RequestWindow(1, now.plus(windowDuration))
            );
            return true;
        }

        // user has reached the limit
        if (current.count() >= maxRequests) {
            return false;
        }

        // cound this request 
        windows.put(
                userId,
                new RequestWindow(
                        current.count() + 1,
                        current.expiresAt()
                )
        );

        return true;
    }
}