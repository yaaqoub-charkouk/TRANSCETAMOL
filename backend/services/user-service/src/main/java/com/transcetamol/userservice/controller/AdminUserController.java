package com.transcetamol.userservice.controller;

import com.transcetamol.userservice.models.User;
import com.transcetamol.userservice.models.enums.*;
import com.transcetamol.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/user/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserRepository users;
    private final com.transcetamol.userservice.service.UserService userService;

    public record Contact(
            @jakarta.validation.constraints.Size(max=30) String phoneNumber,
            @jakarta.validation.constraints.Size(max=255) String addressLine,
            @jakarta.validation.constraints.Size(max=100) String city,
            @jakarta.validation.constraints.Size(max=30) String postalCode,
            @jakarta.validation.constraints.Size(max=100) String country,
            PreferredLanguage preferredLanguage,
            @jakarta.validation.constraints.Size(max=50) String timezone) {}

    @PatchMapping("/{id}/contact")
    public com.transcetamol.userservice.dto.UserResponse update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
            @jakarta.validation.Valid @RequestBody Contact body) {
        requireAdmin(jwt);
        var request = new com.transcetamol.userservice.dto.UpdateUserRequest();
        request.setPhoneNumber(body.phoneNumber());
        request.setAddressLine(body.addressLine());
        request.setCity(body.city());
        request.setPostalCode(body.postalCode());
        request.setCountry(body.country());
        request.setPreferredLanguage(body.preferredLanguage());
        request.setTimezone(body.timezone());
        return userService.updateUserProfile(id, request);
    }

    private void requireAdmin(Jwt jwt) {
        Map<String, Object> realm = jwt == null ? null : jwt.getClaim("realm_access");
        if (realm == null || !(realm.get("roles") instanceof List<?> roles) || !roles.contains("ADMIN")) {
            throw new ResponseStatusException(FORBIDDEN, "Admin access required");
        }
    }

    @GetMapping
    public Page<User> list(@AuthenticationPrincipal Jwt jwt,
                          @RequestParam(defaultValue="") String q,
                          @RequestParam(required=false) Role role,
                          @RequestParam(required=false) RegistrationStatus status,
                          @RequestParam(required=false) Gender gender,
                          @RequestParam(defaultValue="") String city,
                          @RequestParam(defaultValue="") String country,
                          @RequestParam(required=false) Boolean emailVerified,
                          @RequestParam(required=false) Boolean profileCompleted,
                          @RequestParam(defaultValue="0") int page,
                          @RequestParam(defaultValue="10") int size) {
        requireAdmin(jwt);
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(BAD_REQUEST, "Invalid page or size");
        return users.adminSearch(q.trim(), role == null ? "" : role.name(), status, gender,
                city.trim(), country.trim(), emailVerified, profileCompleted,
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id"))));
    }

    @GetMapping("/{id}")
    public User detail(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        requireAdmin(jwt);
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
    }
}
