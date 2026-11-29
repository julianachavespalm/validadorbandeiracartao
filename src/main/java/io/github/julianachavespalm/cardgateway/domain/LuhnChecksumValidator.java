package io.github.julianachavespalm.cardgateway.domain;

/**
 * Validador do algoritmo de Luhn (Mod 10 / ISO/IEC 7812-1).
 * Implementação linear O(n) sem alocações adicionais de memória.
 */
public final class LuhnChecksumValidator {

    private static final int MIN_LENGTH = 13;
    private static final int MAX_LENGTH = 19;

    private LuhnChecksumValidator() {}

    public static boolean isValid(String pan) {
        if (pan == null || pan.length() < MIN_LENGTH || pan.length() > MAX_LENGTH) {
            return false;
        }

        int sum = 0;
        boolean alternate = false;

        for (int i = pan.length() - 1; i >= 0; i--) {
            char ch = pan.charAt(i);
            if (!Character.isDigit(ch)) {
                return false;
            }

            int n = ch - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n -= 9;
                }
            }

            sum += n;
            alternate = !alternate;
        }

        return (sum % 10 == 0);
    }
}
