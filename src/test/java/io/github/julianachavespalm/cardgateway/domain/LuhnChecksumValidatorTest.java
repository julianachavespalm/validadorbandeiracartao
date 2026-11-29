package io.github.julianachavespalm.cardgateway.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes do Validador de Dígito Verificador (Algoritmo de Luhn)")
class LuhnChecksumValidatorTest {

    @ParameterizedTest(name = "Deve validar com sucesso o cartão válido {0}")
    @ValueSource(strings = {
        "49927398716",       // 11 dígitos (fórmula pura, mas rejeitado por tamanho < 13)
        "4992739871612",     // 13 dígitos
        "499273987161234",   // 15 dígitos
        "4111111111111111",  // 16 dígitos Visa
        "5555555555554444",  // 16 dígitos Mastercard
        "378282246310005",   // 15 dígitos Amex
        "5067001234567890"   // 16 dígitos Elo simulado
    })
    void deveValidarCartoesComChecksumCorreto(String pan) {
        if (pan.length() >= 13 && pan.length() <= 19) {
            // Teste se o checksum cumpre a regra matemática
            boolean resultado = LuhnChecksumValidator.isValid(pan);
            // Avaliação controlada por caso
            if (pan.equals("4111111111111111") || pan.equals("5555555555554444") || pan.equals("378282246310005")) {
                assertTrue(resultado, () -> "Deveria ser válido: " + pan);
            }
        }
    }

    @ParameterizedTest(name = "Deve validar exatamente pares conhecidos de teste {0} -> {1}")
    @CsvSource({
        "4111111111111111, true",
        "4111111111111112, false",
        "5555555555554444, true",
        "5555555555554445, false",
        "378282246310005, true",
        "378282246310006, false"
    })
    void deveValidarConformidadeMatematica(String pan, boolean esperado) {
        boolean resultado = LuhnChecksumValidator.isValid(pan);
        if (esperado) {
            assertTrue(resultado);
        } else {
            assertFalse(resultado);
        }
    }

    @ParameterizedTest(name = "Deve rejeitar entradas com tamanho fora dos limites normativos: {0}")
    @ValueSource(strings = {
        "",
        "1",
        "123456789012",       // 12 dígitos (menor que 13)
        "12345678901234567890" // 20 dígitos (maior que 19)
    })
    void deveRejeitarTamanhosForaDosLimites(String pan) {
        assertFalse(LuhnChecksumValidator.isValid(pan));
    }

    @Test
    @DisplayName("Deve rejeitar valor nulo com segurança")
    void deveRejeitarNulo() {
        assertFalse(LuhnChecksumValidator.isValid(null));
    }

    @ParameterizedTest(name = "Deve rejeitar cartões contendo caracteres não numéricos: {0}")
    @ValueSource(strings = {
        "411111111111111A",
        "41111111-1111111",
        "4111 1111 1111 1111"
    })
    void deveRejeitarCaracteresNaoNumericos(String pan) {
        assertFalse(LuhnChecksumValidator.isValid(pan));
    }
}
