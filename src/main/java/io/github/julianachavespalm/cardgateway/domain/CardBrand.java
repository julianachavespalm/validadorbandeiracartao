package io.github.julianachavespalm.cardgateway.domain;

/**
 * Enumeração das bandeiras de cartão suportadas pelo ecossistema.
 */
public enum CardBrand {
    ELO("Elo"),
    HIPERCARD("Hipercard"),
    VISA("Visa"),
    MASTERCARD("MasterCard"),
    AMERICAN_EXPRESS("American Express"),
    DISCOVER("Discover"),
    DINERS_CLUB("Diners Club"),
    JCB("JCB"),
    DESCONHECIDA("Desconhecida");

    private final String descricao;

    CardBrand(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
