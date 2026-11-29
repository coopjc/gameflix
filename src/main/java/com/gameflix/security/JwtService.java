package com.gameflix.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import com.gameflix.model.UserRole;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    public JwtService(JwtEncoder jwtEncoder, JwtDecoder jwtDecoder) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
    }

    public String generateToken(UUID userId, UserRole role) {
        long expirationMin = 60;
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("GameFlix")
                .issuedAt(now)
                .expiresAt(now.plus(expirationMin, ChronoUnit.MINUTES))
                .subject(String.valueOf(userId))
                .claim("id", userId)
                .claim("role", role.toString())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public UUID extractUserId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}