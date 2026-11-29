package io.github.julianachavespalm.cardgateway.domain;

/**
 * Detector determinístico de bandeiras de cartão de crédito e débito.
 * A ordem de verificação é estrita para evitar falso-positivo em faixas compartilhadas.
 */
public final class CardBrandDetector {

    private CardBrandDetector() {}

    public static CardBrand detect(String pan) {
        if (pan == null || pan.length() < 13 || pan.length() > 19) {
            return CardBrand.DESCONHECIDA;
        }

        // 1. Elo tem prioridade devido a sobreposição com faixas 4011 e 65
        if (EloBinCatalog.isElo(pan)) {
            return CardBrand.ELO;
        }

        // 2. Hipercard (mercado nacional)
        if (isHipercard(pan)) {
            return CardBrand.HIPERCARD;
        }

        // 3. American Express (15 dígitos, 34 ou 37)
        if (pan.length() == 15 && (pan.startsWith("34") || pan.startsWith("37"))) {
            return CardBrand.AMERICAN_EXPRESS;
        }

        // 4. Diners Club (14 dígitos, 300-305, 36, 38)
        if (isDinersClub(pan)) {
            return CardBrand.DINERS_CLUB;
        }

        // 5. Visa (começa com 4, comprimentos 13, 16 ou 19)
        if (pan.startsWith("4") && (pan.length() == 13 || pan.length() == 16 || pan.length() == 19)) {
            return CardBrand.VISA;
        }

        // 6. Mastercard (51-55 ou 2221-2720, comprimento 16)
        if (isMastercard(pan)) {
            return CardBrand.MASTERCARD;
        }

        // 7. Discover (6011, 644-649, 65, comprimento 16 ou 19)
        if (isDiscover(pan)) {
            return CardBrand.DISCOVER;
        }

        // 8. JCB (3528-3589, comprimento 16 a 19)
        if (isJcb(pan)) {
            return CardBrand.JCB;
        }

        return CardBrand.DESCONHECIDA;
    }

    private static boolean isHipercard(String pan) {
        if (pan.length() != 13 && pan.length() != 16 && pan.length() != 19) {
            return false;
        }
        return pan.startsWith("606282") || pan.startsWith("3841");
    }

    private static boolean isDinersClub(String pan) {
        if (pan.length() != 14) {
            return false;
        }
        if (pan.startsWith("36") || pan.startsWith("38")) {
            return true;
        }
        if (pan.length() >= 3) {
            int prefix3 = Integer.parseInt(pan.substring(0, 3));
            return prefix3 >= 300 && prefix3 <= 305;
        }
        return false;
    }

    private static boolean isMastercard(String pan) {
        if (pan.length() != 16) {
            return false;
        }
        int prefix2 = Integer.parseInt(pan.substring(0, 2));
        if (prefix2 >= 51 && prefix2 <= 55) {
            return true;
        }
        int prefix4 = Integer.parseInt(pan.substring(0, 4));
        return prefix4 >= 2221 && prefix4 <= 2720;
    }

    private static boolean isDiscover(String pan) {
        if (pan.length() != 16 && pan.length() != 19) {
            return false;
        }
        if (pan.startsWith("6011") || pan.startsWith("65")) {
            return true;
        }
        int prefix3 = Integer.parseInt(pan.substring(0, 3));
        return prefix3 >= 644 && prefix3 <= 649;
    }

    private static boolean isJcb(String pan) {
        if (pan.length() < 16 || pan.length() > 19) {
            return false;
        }
        int prefix4 = Integer.parseInt(pan.substring(0, 4));
        return prefix4 >= 3528 && prefix4 <= 3589;
    }
}
