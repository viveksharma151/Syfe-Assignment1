package com.syfe.finance.dto;

public record AuthResponse(
        String token,
        String username,
        String message
) {}
