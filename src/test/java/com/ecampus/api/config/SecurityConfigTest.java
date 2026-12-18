package com.ecampus.api.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {
    @Test
    void lesAnciensRolesDesJetonsRestentAcceptes() {
        var jwt = Jwt.withTokenValue("legacy-token")
            .header("alg", "HS256")
            .claim("authorities", List.of("ROLE_ETUDIANT", "ROLE_ENSEIGNANT"))
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(60))
            .build();

        var authentification = new SecurityConfig().jwtAuthenticationConverter().convert(jwt);

        assertEquals(List.of("ROLE_STUDENT", "ROLE_TEACHER"),
            authentification.getAuthorities().stream().map(Object::toString)
                .filter(authority -> authority.startsWith("ROLE_")).toList());
    }
}
