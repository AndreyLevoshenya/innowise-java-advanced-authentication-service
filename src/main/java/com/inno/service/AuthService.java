package com.inno.service;

import com.inno.repository.model.Credential;
import com.inno.repository.model.Role;
import com.inno.service.dto.LoginDtoRequest;
import com.inno.service.dto.RefreshDtoRequest;
import com.inno.service.dto.RegisterDtoRequest;
import com.inno.service.dto.RegisterDtoResponse;
import com.inno.service.dto.TokenDtoResponse;
import com.inno.service.exception.AuthException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.inno.service.exception.ExceptionErrorCodes.AUTHENTICATION_FAILED;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final CredentialService credentialService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService, PasswordEncoder passwordEncoder, CredentialService credentialService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
        this.credentialService = credentialService;
    }

    @Transactional
    public RegisterDtoResponse register(RegisterDtoRequest request) {

        if (credentialService.existsByUsername(request.username())) {
            throw new AuthException(
                    String.format(
                            AUTHENTICATION_FAILED.getErrorMessage(),
                            "Username already exists"
                    )
            );
        }

        UUID userId = UUID.randomUUID();

        Credential credential = new Credential(
                userId,
                request.username(),
                passwordEncoder.encode(request.password()),
                Role.USER
        );

        credentialService.save(credential);

        String serviceAccessToken = jwtService.generateServiceAccessToken();

        return new RegisterDtoResponse(
                userId,
                serviceAccessToken
        );
    }

    public TokenDtoResponse login(LoginDtoRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        Credential credential = (Credential) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(credential);
        String refreshToken = refreshTokenService.create(credential.getUserId());

        return new TokenDtoResponse(accessToken, refreshToken);
    }


    public TokenDtoResponse refresh(RefreshDtoRequest request) {
        UUID userId = refreshTokenService.validateAndGetUserId(
                request.refreshToken()
        );

        Credential credential = credentialService.findByUserId(userId);

        String accessToken = jwtService.generateAccessToken(credential);
        String refreshToken = refreshTokenService.rotate(
                request.refreshToken(),
                userId
        );

        return new TokenDtoResponse(accessToken, refreshToken);
    }

}
