package com.ecampus.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JetonServiceTest {
    @Test
    void leJetonEmisContientLIdentifiantEtLeRole() {
        SecretKey cle = new SecretKeySpec(
            "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        var encodeur = new NimbusJwtEncoder(new ImmutableSecret<>(cle));
        JwtDecoder decodeur = NimbusJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
        var service = new JetonService(encodeur, Duration.ofMinutes(15));
        var authentification = new UsernamePasswordAuthenticationToken(
            "amina", null, List.of(new SimpleGrantedAuthority("ROLE_STUDENT")));

        var reponse = service.creer(authentification);
        var jeton = decodeur.decode(reponse.accessToken());

        assertEquals("amina", jeton.getSubject());
        assertEquals(List.of("ROLE_STUDENT"), jeton.getClaimAsStringList("authorities"));
        assertEquals("Bearer", reponse.type());
    }
}
