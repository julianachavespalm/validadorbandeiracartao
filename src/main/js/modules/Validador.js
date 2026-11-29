/**
 * Módulo: Validador
 * Responsabilidade: Validar números de cartão e identificar bandeiras.
 */

import { CartaoBandeiras, isElo } from './cartaoBandeiras.js';
import LuhnService from './LuhnService.js';

class Validador {
    static MIN_DIGITOS = 13;
    static MAX_DIGITOS = 19;

    static isComprimentoValido(numero) {
        return numero.length >= this.MIN_DIGITOS && numero.length <= this.MAX_DIGITOS;
    }

    static identificarBandeira(numero) {
        if (!numero) return null;
        const limpo = String(numero).replace(/\D/g, '');

        // 1. Elo tem prioridade por sobreposição
        if (isElo(limpo)) {
            return "Elo";
        }

        for (const [bandeira, config] of Object.entries(CartaoBandeiras)) {
            if (bandeira === "Elo") continue;
            try {
                if (config.regex && config.regex.test(limpo)) {
                    return bandeira;
                }
            } catch (err) {
                console.warn(`Erro ao testar bandeira ${bandeira}:`, err);
            }
        }
        return null;
    }

    static validar(numeroCartao) {
        const limpo = String(numeroCartao).replace(/\D/g, '');
        if (!this.isComprimentoValido(limpo)) {
            return {
                valido: false,
                mensagem: 'O número deve ter entre 13 e 19 dígitos',
                luhnValido: false
            };
        }

        const bandeira = this.identificarBandeira(limpo);
        const luhn = LuhnService.calcular(limpo);

        if (bandeira) {
            return {
                valido: true,
                mensagem: bandeira,
                bandeira: bandeira,
                luhnValido: luhn.valido,
                luhnDetalhes: luhn
            };
        }

        return {
            valido: false,
            mensagem: 'Bandeira desconhecida',
            bandeira: 'Bandeira desconhecida',
            luhnValido: luhn.valido,
            luhnDetalhes: luhn
        };
    }
}

export default Validador;

if (typeof window !== 'undefined') {
    window._identificarBandeira = function (valor) {
        try {
            const s = String(valor).replace(/\D/g, '');
            return Validador.identificarBandeira(s);
        } catch (err) {
            console.error('Erro em _identificarBandeira:', err);
            return null;
        }
    };
}
