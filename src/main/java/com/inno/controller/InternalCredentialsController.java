package com.inno.controller;

import com.inno.service.AuthService;
import com.inno.service.CredentialService;
import com.inno.service.dto.RegisterDtoRequest;
import com.inno.service.dto.RegisterDtoResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("internal/credentials")
public class InternalCredentialsController {

    private final CredentialService credentialService;
    private final AuthService authService;

    public InternalCredentialsController(CredentialService credentialService, AuthService authService) {
        this.credentialService = credentialService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<RegisterDtoResponse> register(@Valid @RequestBody RegisterDtoRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteCredentials(
            @PathVariable UUID userId
    ) {
        credentialService.deleteByUserId(userId);

        return ResponseEntity.noContent().build();
    }
}