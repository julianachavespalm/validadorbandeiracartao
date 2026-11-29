package io.github.julianachavespalm.cardgateway.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Objeto de Valor imutável representando a data de validade do cartão.
 */
public record ExpirationDate(int month, int year) {

    public ExpirationDate {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Mês de expiração inválido: deve estar entre 1 e 12.");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Ano de expiração inválido: deve estar entre 2000 e 2100.");
        }
    }

    public static ExpirationDate of(int month, int year) {
        return new ExpirationDate(month, year);
    }

    public boolean isExpired(LocalDate referenceDate) {
        if (referenceDate == null) {
            referenceDate = LocalDate.now();
        }
        YearMonth currentYearMonth = YearMonth.from(referenceDate);
        YearMonth cardYearMonth = YearMonth.of(year, month);
        return cardYearMonth.isBefore(currentYearMonth);
    }

    public String toIsoEndOfMonth() {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate lastDay = ym.atEndOfMonth();
        return lastDay.format(DateTimeFormatter.ISO_LOCAL_DATE) + "T23:59:59Z";
    }

    @Override
    public String toString() {
        return String.format("%02d/%d", month, year % 100);
    }
}
