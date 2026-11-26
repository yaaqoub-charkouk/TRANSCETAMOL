package transcetamol.aiservice.exception;

import com.openai.errors.OpenAIServiceException;
import com.openai.errors.OpenAIIoException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import transcetamol.aiservice.dto.ChatStreamEvent;

import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.TimeoutException;



@Component
public class ChatStreamErrorHandler {

    public ChatStreamEvent handle(Throwable error) {
        Set<Throwable> visited =
                Collections.newSetFromMap(new IdentityHashMap<>());

        boolean connectionFailure = false;
        boolean aiConnectionFailure = false;

        // identify and return the correct error to the front ;
        for (Throwable cause = error;
             cause != null && visited.add(cause);
             cause = cause.getCause()) {

            if (cause instanceof OpenAIServiceException apiError) {
                return switch (apiError.statusCode()) {
                    case 400, 422 -> event(
                            "AI_INVALID_REQUEST",
                            "The AI provider could not process the request."
                    );
                    case 401, 403 -> event(
                            "AI_CONFIGURATION_ERROR",
                            "The AI provider authentication failed."
                    );
                    case 404 -> event(
                            "AI_MODEL_UNAVAILABLE",
                            "The configured AI model is unavailable."
                    );
                    case 429 -> event(
                            "AI_QUOTA_EXCEEDED",
                            "The AI request limit was reached. Please try again later."
                    );
                    case 408, 504 -> timeout();
                    default -> event(
                            "AI_UNAVAILABLE",
                            "The AI provider is unavailable. Please try again later."
                    );
                };
            }

            if (cause instanceof RestClientResponseException responseError) {
                return switch (responseError.getStatusCode().value()) {
                    case 401 -> event(
                            "AUTHENTICATION_REQUIRED",
                            "Your session could not be verified. Please sign in again."
                    );
                    case 403 -> event(
                            "ACCESS_DENIED",
                            "You do not have permission to access the requested records."
                    );
                    case 404 -> event(
                            "RECORDS_UNAVAILABLE",
                            "The requested records are unavailable."
                    );
                    default -> event(
                            "MEDICAL_SERVICE_UNAVAILABLE",
                            "Medical records could not be retrieved. Please try again later."
                    );
                };
            }

            if (cause instanceof ResourceAccessException) {
                connectionFailure = true;
            }

            if (cause instanceof OpenAIIoException) {
                aiConnectionFailure = true;
            }

            if (cause instanceof TimeoutException
                    || cause instanceof SocketTimeoutException) {
                return timeout();
            }
        }

        if (aiConnectionFailure) {
            return event(
                    "AI_UNAVAILABLE",
                    "The AI provider could not be reached. Please try again later."
            );
        }

        if (connectionFailure) {
            return event(
                    "MEDICAL_SERVICE_UNAVAILABLE",
                    "The medical service could not be reached."
            );
        }

        return event(
                "AI_REQUEST_FAILED",
                "Unable to complete the response. Please try again later."
        );
    }

    private ChatStreamEvent timeout() {
        return event(
                "REQUEST_TIMEOUT",
                "The request took too long. Please try again."
        );
    }

    private ChatStreamEvent event(String code, String message) {
        return new ChatStreamEvent("error", message, code);
    }
}