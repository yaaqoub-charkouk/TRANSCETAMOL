package com.transcetamol.communicationservice.controller;

import com.transcetamol.communicationservice.dto.PatientDashboardDtos.Response;
import com.transcetamol.communicationservice.security.ChatActor;
import com.transcetamol.communicationservice.service.PatientDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/dashboard")
public class PatientDashboardController {
    private final PatientDashboardService dashboard;

    @GetMapping("/patient")
    public Response patient(Principal principal) {
        return dashboard.get(ChatActor.from(principal));
    }
}
