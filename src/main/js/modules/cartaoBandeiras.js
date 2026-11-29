/**
 * Configurações especializadas de bandeiras de cartão
 * Trata o catálogo de faixas da Elo e bandeiras internacionais.
 */

const ELO_PREFIXES = [
    "401178", "401179", "438935", "457631", "457632", "504175", "627780", "636297", "636368"
];

const ELO_RANGES = [
    [506699, 506778],
    [509000, 509999],
    [650031, 650033],
    [650035, 650051],
    [650405, 650439],
    [650485, 650538],
    [650541, 650598],
    [650700, 650718],
    [650720, 650727],
    [650901, 650978],
    [651652, 651674],
    [655000, 655019],
    [655021, 655058]
];

export function isElo(pan) {
    if (!pan || pan.length !== 16) return false;
    for (const prefix of ELO_PREFIXES) {
        if (pan.startsWith(prefix)) return true;
    }
    if (pan.length >= 6) {
        const p6 = parseInt(pan.substring(0, 6), 10);
        for (const [start, end] of ELO_RANGES) {
            if (p6 >= start && p6 <= end) return true;
        }
    }
    return false;
}

export const CartaoBandeiras = {
    "Elo": {
        customCheck: isElo,
        lengths: [16]
    },
    "Hipercard": {
        regex: /^(606282|3841)[0-9]{10,12}$/,
        lengths: [13, 16, 19]
    },
    "Visa": {
        regex: /^4[0-9]{12}(?:[0-9]{3})?$/,
        lengths: [13, 16, 19]
    },
    "Mastercard": {
        regex: /^(5[1-5][0-9]{14}|2(22[1-9][0-9]{12}|2[3-9][0-9]{13}|[3-6][0-9]{14}|7[0-1][0-9]{13}|720[0-9]{12}))$/,
        lengths: [16]
    },
    "American Express": {
        regex: /^3[47][0-9]{13}$/,
        lengths: [15]
    },
    "Discover": {
        regex: /^6(?:011|5[0-9]{2}|4[4-9][0-9])[0-9]{12}$/,
        lengths: [16, 19]
    },
    "Diners Club": {
        regex: /^3(?:0[0-5]|[68][0-9])[0-9]{11}$/,
        lengths: [14]
    }
};
