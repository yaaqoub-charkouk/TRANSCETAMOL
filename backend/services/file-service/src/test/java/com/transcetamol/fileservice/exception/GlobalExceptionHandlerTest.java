package com.transcetamol.fileservice.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleFileNotFoundException_returns404() {
        FileNotFoundException ex = new FileNotFoundException("File not found: test.pdf");

        ResponseEntity<Map<String, Object>> response = handler.handleFileNotFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("File not found");
        assertThat(response.getBody().get("message")).isEqualTo("File not found: test.pdf");
        assertThat(response.getBody().get("status")).isEqualTo(404);
        assertThat(response.getBody().get("timestamp")).isNotNull();
    }

    @Test
    void handleFileNotFoundException_withCause_returns404() {
        FileNotFoundException ex = new FileNotFoundException("File not found", new RuntimeException("disk error"));

        ResponseEntity<Map<String, Object>> response = handler.handleFileNotFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().get("message")).isEqualTo("File not found");
    }

    @Test
    void handleFileValidationException_returns400() {
        FileValidationException ex = new FileValidationException("File is empty");

        ResponseEntity<Map<String, Object>> response = handler.handleFileValidationException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("File validation failed");
        assertThat(response.getBody().get("message")).isEqualTo("File is empty");
        assertThat(response.getBody().get("status")).isEqualTo(400);
    }

    @Test
    void handleFileValidationException_withCause_returns400() {
        FileValidationException ex = new FileValidationException("Upload failed", new RuntimeException("IO error"));

        ResponseEntity<Map<String, Object>> response = handler.handleFileValidationException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("message")).isEqualTo("Upload failed");
    }

    @Test
    void handleMaxUploadSizeExceededException_returns413() {
        MaxUploadSizeExceededException ex = new MaxUploadSizeExceededException(52428800L);

        ResponseEntity<Map<String, Object>> response = handler.handleMaxUploadSizeExceededException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("File too large");
        assertThat(response.getBody().get("message")).isEqualTo("Maximum file size is 50MB");
        assertThat(response.getBody().get("status")).isEqualTo(413);
    }

    @Test
    void handleGenericException_returns500() {
        Exception ex = new RuntimeException("Something went wrong");

        ResponseEntity<Map<String, Object>> response = handler.handleGenericException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("Internal server error");
        assertThat(response.getBody().get("message")).isEqualTo("An unexpected error occurred. Please try again later.");
        assertThat(response.getBody().get("status")).isEqualTo(500);
    }

    @Test
    void allErrorResponses_containTimestamp() {
        ResponseEntity<Map<String, Object>> notFound = handler.handleFileNotFoundException(
            new FileNotFoundException("test"));
        ResponseEntity<Map<String, Object>> badRequest = handler.handleFileValidationException(
            new FileValidationException("test"));
        ResponseEntity<Map<String, Object>> payloadTooLarge = handler.handleMaxUploadSizeExceededException(
            new MaxUploadSizeExceededException(100L));
        ResponseEntity<Map<String, Object>> serverError = handler.handleGenericException(
            new RuntimeException("test"));

        assertThat(notFound.getBody()).containsKey("timestamp");
        assertThat(badRequest.getBody()).containsKey("timestamp");
        assertThat(payloadTooLarge.getBody()).containsKey("timestamp");
        assertThat(serverError.getBody()).containsKey("timestamp");
    }

    @Test
    void errorResponses_haveCorrectHttpStatus() {
        assertThat(handler.handleFileNotFoundException(new FileNotFoundException("")).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(handler.handleFileValidationException(new FileValidationException("")).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.handleMaxUploadSizeExceededException(new MaxUploadSizeExceededException(0L)).getStatusCode())
            .isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(handler.handleGenericException(new Exception()).getStatusCode())
            .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
