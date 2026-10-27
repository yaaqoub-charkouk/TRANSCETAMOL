package com.transcetamol.communicationservice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ChatException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    public ChatException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static ChatException forbidden() {
        return new ChatException(HttpStatus.FORBIDDEN, "CHAT_FORBIDDEN", "You cannot perform this chat operation");
    }

    public static ChatException notFound() {
        return new ChatException(HttpStatus.NOT_FOUND, "CHAT_NOT_FOUND", "Conversation or message not found");
    }

    public static ChatException unavailable(String dependency) {
        return new ChatException(HttpStatus.SERVICE_UNAVAILABLE, "DEPENDENCY_UNAVAILABLE", dependency + " is unavailable");
    }
}
