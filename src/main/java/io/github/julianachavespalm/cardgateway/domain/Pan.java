package io.github.julianachavespalm.cardgateway.domain;

import java.util.Objects;

/**
 * Objeto de Valor imutável representando o Número Primário da Conta (PAN).
 * Garante validações estruturais e sanitização compulsória em logs (PCI-DSS).
 */
public final class Pan {

    private final String value;
    private final CardBrand brand;
    private final boolean luhnValid;

    public Pan(String rawPan) {
        if (rawPan == null) {
            throw new IllegalArgumentException("O número do cartão não pode ser nulo.");
        }

        String sanitized = rawPan.replaceAll("\\s+", "").replaceAll("-", "");
        if (!sanitized.matches("\\d{13,19}")) {
            throw new IllegalArgumentException("O número do cartão deve conter apenas dígitos e entre 13 e 19 caracteres.");
        }

        this.value = sanitized;
        this.brand = CardBrandDetector.detect(sanitized);
        this.luhnValid = LuhnChecksumValidator.isValid(sanitized);
    }

    public static Pan of(String rawPan) {
        return new Pan(rawPan);
    }

    public String getValue() {
        return value;
    }

    public CardBrand getBrand() {
        return brand;
    }

    public boolean isLuhnValid() {
        return luhnValid;
    }

    public String getBin() {
        return value.substring(0, Math.min(6, value.length()));
    }

    public String getLastFourDigits() {
        return value.substring(value.length() - 4);
    }

    /**
     * Retorna o PAN mascarado no padrão PCI-DSS preservando os primeiros 6 dígitos (BIN)
     * e os últimos 4 dígitos, ocultando todos os dígitos intermediários.
     */
    public String getMasked() {
        int length = value.length();
        if (length < 10) {
            return "****";
        }

        String firstSix = value.substring(0, 6);
        String lastFour = value.substring(length - 4);
        int maskedCount = length - 10;
        String stars = "*".repeat(maskedCount);

        String unformatted = firstSix + stars + lastFour;

        // Formatação com espaçamento a cada 4 caracteres para legibilidade defensiva
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < unformatted.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                sb.append(' ');
            }
            sb.append(unformatted.charAt(i));
        }
        return sb.toString();
    }

    /**
     * Sobrescrita obrigatória para impedir vazamento acidental de dados sensíveis em logs.
     */
    @Override
    public String toString() {
        return getMasked();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pan pan)) return false;
        return Objects.equals(value, pan.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
