package trancetamol.appointment.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    @GetMapping("/hello")
    public String greeting(){
        return "hello, world!";
    }
    
    @GetMapping("/hello2")
    public String greeting2(){
        return "hello, world! 2";
    }

    
}
