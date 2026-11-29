package io.github.julianachavespalm.cardgateway.domain;

import java.util.Objects;

/**
 * Objeto de Valor imutável representando o nome do titular do cartão.
 */
public record HolderName(String value) {

    public HolderName {
        Objects.requireNonNull(value, "O nome do titular não pode ser nulo.");
        String normalized = value.trim().replaceAll("\\s+", " ").toUpperCase();
        if (normalized.length() < 2 || normalized.length() > 60) {
            throw new IllegalArgumentException("O nome do titular deve conter entre 2 e 60 caracteres.");
        }
        value = normalized;
    }

    public static HolderName of(String value) {
        return new HolderName(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
