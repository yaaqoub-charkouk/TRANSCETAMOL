package transcetamol.medical.dto.error;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
public class ErrorBody {
    private String  code;
    private String  message;
}
