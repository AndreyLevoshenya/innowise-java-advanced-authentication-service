package com.inno.service;

import com.inno.repository.model.Credential;
import com.inno.repository.model.Role;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(JwtService.class);
    private static final int SERVICE_TTL = 300;

    private final PrivateKey privateKey;
    private final Duration ttl;

    public JwtService(
            @Value("${jwt.private-key}") Resource privateKeyResource,
            @Value("${jwt.ttl}") Duration ttl
    ) throws IOException, GeneralSecurityException {
        this.privateKey = loadPrivateKey(privateKeyResource);
        this.ttl = ttl;
    }

    public String generateAccessToken(Credential credential) {
        Instant now = Instant.now();

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", credential.getUserId());
        claims.put(
                "authorities",
                credential.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );

        LOGGER.debug(
                "Generating access token for user {}",
                credential.getUsername()
        );

        return Jwts.builder()
                .claims(claims)
                .subject(credential.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public String generateServiceAccessToken(String subject) {
        Instant now = Instant.now();

        Map<String, Object> claims = new HashMap<>();
        claims.put(
                "authorities",
                List.of(Role.SERVICE)
        );

        LOGGER.debug("Generating access token for auth service");

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(SERVICE_TTL)))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    private PrivateKey loadPrivateKey(Resource resource)
            throws IOException, GeneralSecurityException {
        String pem = readPem(resource);
        byte[] encoded = Base64.getDecoder().decode(
                pem.replace("-----BEGIN PRIVATE KEY-----", "")
                        .replace("-----END PRIVATE KEY-----", "")
                        .replaceAll("\\s", "")
        );

        KeyFactory factory = KeyFactory.getInstance("RSA");

        return factory.generatePrivate(
                new PKCS8EncodedKeySpec(encoded)
        );
    }

    private String readPem(Resource resource) throws IOException {
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }
}
