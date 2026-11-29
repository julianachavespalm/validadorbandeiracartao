package io.github.julianachavespalm.cardgateway.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Objeto de Valor imutável representando o identificador opaco do cartão tokenizado.
 */
public record CardToken(UUID value) {

    public CardToken {
        Objects.requireNonNull(value, "O identificador do token não pode ser nulo.");
    }

    public static CardToken generate() {
        return new CardToken(UUID.randomUUID());
    }

    public static CardToken fromString(String uuidString) {
        Objects.requireNonNull(uuidString, "A representação textual do token não pode ser nula.");
        return new CardToken(UUID.fromString(uuidString));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
