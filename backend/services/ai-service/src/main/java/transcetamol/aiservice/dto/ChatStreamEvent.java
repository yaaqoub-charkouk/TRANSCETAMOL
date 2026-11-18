package transcetamol.aiservice.dto;



// code is optional it may be null
public record ChatStreamEvent(
        String type,
        String text,
        String code
) {

    public ChatStreamEvent(String type, String text) {
        this(type, text, null);
    }

}