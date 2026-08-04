package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.dto.*;
import com.transcetamol.userservice.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/secretaries")
public class SecretaryController {

    private final UserService userService;

    public SecretaryController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}/doctors")
    public ResponseEntity<List<DoctorSecretaryResponse>> getSecretaryDoctors(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getSecretaryDoctors(id));
    }
}
