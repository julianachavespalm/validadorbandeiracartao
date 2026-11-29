/**
 * Módulo: LuhnService
 * Implementação determinística do Algoritmo de Luhn (ISO/IEC 7812-1)
 * com detalhamento passo a passo para telemetria visual.
 */
export class LuhnService {

    /**
     * Valida o número do cartão utilizando o algoritmo de Luhn e calcula os passos intermediários.
     * @param {string} rawPan
     * @returns {{valido: boolean, soma: number, passos: Array<{digito: number, duplicado: number, somado: number}>}}
     */
    static calcular(rawPan) {
        const pan = String(rawPan).replace(/\D/g, '');
        if (pan.length < 13 || pan.length > 19) {
            return { valido: false, soma: 0, passos: [] };
        }

        let soma = 0;
        let alternar = false;
        const passos = [];

        for (let i = pan.length - 1; i >= 0; i--) {
            const n = parseInt(pan.charAt(i), 10);
            let duplicado = n;
            let somado = n;

            if (alternar) {
                duplicado = n * 2;
                somado = duplicado > 9 ? duplicado - 9 : duplicado;
            }

            soma += somado;
            passos.unshift({ digito: n, duplicado, somado });
            alternar = !alternar;
        }

        return {
            valido: soma % 10 === 0,
            soma,
            passos
        };
    }
}

export default LuhnService;
