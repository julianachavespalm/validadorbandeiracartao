package io.github.julianachavespalm.cardgateway.api.dto;

import java.util.UUID;

/**
 * DTO de resposta contendo o token opaco do cartão e os metadados autorizados (PCI-DSS).
 */
public record TokenizeCardResponse(
    UUID cardToken,
    String brand,
    String maskedPan,
    boolean luhnValid,
    String expiresAt,
    int tokenTtlSeconds,
    String processedAt
) {}
