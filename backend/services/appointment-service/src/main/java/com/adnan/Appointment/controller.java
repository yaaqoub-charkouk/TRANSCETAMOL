
package com.adnan.appointment;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/test")
public class controller{

    @GetMapping("/hello")
    public String hello(Authentication auth){
        return auth.getName();
    }
}