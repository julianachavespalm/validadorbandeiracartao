package io.github.julianachavespalm.cardgateway.domain;

import java.time.Instant;

/**
 * Registro de cartão tokenizado armazenado com TTL seguro.
 * Em conformidade com PCI-DSS, nunca armazena o código de segurança (CVV).
 */
public record TokenizedCard(
    CardToken token,
    String maskedPan,
    CardBrand brand,
    String expiresAt,
    Instant createdAt
) {}
