
package trancetamol.appointment;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class Controller {

    @GetMapping("/appointments")
    public String appointments() {
        return "Hello from Appointment Service";
    }

    
}