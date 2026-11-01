package transcetamol.aiservice.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import transcetamol.aiservice.enums.external.medical_service.external.user_service.Role;

import java.util.Arrays;
import java.util.List;
import java.util.Map;


@Component
public class JwtRoleExtractor {

    public Role extractRole(Jwt jwt) {

        if (jwt == null) {
            throw new AccessDeniedException(
                    "Authenticated user is required"
            );
        }

        Object realmAccessClaim = jwt.getClaim("realm_access");

        if (!(realmAccessClaim instanceof Map<?, ?> realmAccess)
                || !(realmAccess.get("roles") instanceof List<?> tokenRoles)) {
            throw new AccessDeniedException(
                    "Application role is missing"
            );
        }

        List<Role> applicationRoles = Arrays.stream(Role.values())
                .filter(role -> tokenRoles.contains(role.name()))
                .toList();

        if (applicationRoles.isEmpty()) {
            throw new AccessDeniedException(
                    "Application role is missing"
            );
        }

        if (applicationRoles.size() > 1) {
            throw new AccessDeniedException(
                    "Expected exactly one application role"
            );
        }

        return applicationRoles.get(0);
    }
}