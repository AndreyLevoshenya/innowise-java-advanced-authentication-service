package com.inno.service.dto;

import java.util.UUID;

public record RegisterDtoResponse(
        UUID userId,
        String serviceAccessToken
) {}
