package io.github.julianachavespalm.cardgateway.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO de requisição para tokenização de cartão.
 * O método toString() é sanitizado compulsóriamente para evitar vazamentos em logs (PCI-DSS).
 */
public record TokenizeCardRequest(
    @NotBlank(message = "O nome do titular é obrigatório.")
    String holderName,

    @NotBlank(message = "O número do cartão é obrigatório.")
    @Pattern(regexp = "^[0-9\\s-]{13,23}$", message = "O formato do cartão deve conter apenas dígitos numéricos.")
    String cardNumber,

    @Min(value = 1, message = "O mês de expiração deve ser no mínimo 1.")
    @Max(value = 12, message = "O mês de expiração deve ser no máximo 12.")
    int expirationMonth,

    @Min(value = 2024, message = "O ano de expiração deve ser igual ou superior ao ano corrente.")
    @Max(value = 2100, message = "O ano de expiração excede o limite suportado.")
    int expirationYear,

    @NotBlank(message = "O código verificador (CVV) é obrigatório.")
    @Pattern(regexp = "^[0-9]{3,4}$", message = "O CVV deve conter 3 ou 4 dígitos numéricos.")
    String cvv
) {

    @Override
    public String toString() {
        String cleanNumber = cardNumber != null ? cardNumber.replaceAll("\\D", "") : "";
        String masked = cleanNumber.length() >= 10
            ? cleanNumber.substring(0, 6) + "** **** " + cleanNumber.substring(cleanNumber.length() - 4)
            : "****";
        return "TokenizeCardRequest[holderName=" + holderName + ", cardNumber=" + masked + ", exp=" + expirationMonth + "/" + expirationYear + ", cvv=***]";
    }
}
