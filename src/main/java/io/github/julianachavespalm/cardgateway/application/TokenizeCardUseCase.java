package io.github.julianachavespalm.cardgateway.application;

import io.github.julianachavespalm.cardgateway.api.dto.TokenizeCardRequest;
import io.github.julianachavespalm.cardgateway.api.dto.TokenizeCardResponse;
import io.github.julianachavespalm.cardgateway.domain.*;
import io.github.julianachavespalm.cardgateway.domain.exception.CardExpiredException;
import io.github.julianachavespalm.cardgateway.domain.exception.InvalidLuhnChecksumException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class TokenizeCardUseCase {

    private static final int DEFAULT_TTL_SECONDS = 900; // 15 minutos (ADR-001)

    private final CardTokenVault vault;

    public TokenizeCardUseCase(CardTokenVault vault) {
        this.vault = vault;
    }

    public TokenizeCardResponse execute(TokenizeCardRequest request) {
        Pan pan = Pan.of(request.cardNumber());

        if (!pan.isLuhnValid()) {
            throw new InvalidLuhnChecksumException(
                "O número fornecido não cumpre a equação matemática do Algoritmo de Luhn (ISO/IEC 7812-1)."
            );
        }

        ExpirationDate expiration = ExpirationDate.of(request.expirationMonth(), request.expirationYear());
        if (expiration.isExpired(LocalDate.now())) {
            throw new CardExpiredException("A data de validade do cartão expirou.");
        }

        HolderName holder = HolderName.of(request.holderName());
        CardToken token = CardToken.generate();

        vault.save(token, pan, expiration, holder, DEFAULT_TTL_SECONDS);

        return new TokenizeCardResponse(
            token.value(),
            pan.getBrand().name(),
            pan.getMasked(),
            pan.isLuhnValid(),
            expiration.toIsoEndOfMonth(),
            DEFAULT_TTL_SECONDS,
            DateTimeFormatter.ISO_INSTANT.format(Instant.now())
        );
    }
}
