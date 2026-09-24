package transcetamol.bffservice.controllers.patient;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import transcetamol.bffservice.services.patient.PatientDashboardService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bff/patient/dashboard")
public class PatientDashboardController {

    private final PatientDashboardService patientDashboardService;


    @GetMapping
    public ResponseEntity<>



}
