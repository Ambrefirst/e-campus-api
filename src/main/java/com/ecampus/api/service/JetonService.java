package com.ecampus.api.service;

import com.ecampus.api.dto.ObjetsApi.JetonReponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JetonService {
    private final JwtEncoder encodeur;
    private final Duration dureeValidite;

    public JetonService(JwtEncoder encodeur, @Value("${app.jwt.ttl:PT1H}") Duration dureeValidite) {
        if (dureeValidite.isZero() || dureeValidite.isNegative()) {
            throw new IllegalArgumentException("Token validity duration must be positive");
        }
        this.encodeur = encodeur;
        this.dureeValidite = dureeValidite;
    }

    public JetonReponse creer(Authentication authentification) {
        Instant maintenant = Instant.now();
        Instant expiration = maintenant.plus(dureeValidite);
        var autorites = authentification.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .toList();
        JwtClaimsSet revendications = JwtClaimsSet.builder()
            .issuer("e-campus-api")
            .issuedAt(maintenant)
            .expiresAt(expiration)
            .subject(authentification.getName())
            .claim("authorities", autorites)
            .build();
        String valeur = encodeur.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(), revendications)).getTokenValue();
        return new JetonReponse(valeur, "Bearer", expiration);
    }
}
