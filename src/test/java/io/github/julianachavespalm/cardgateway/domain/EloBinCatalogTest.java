package io.github.julianachavespalm.cardgateway.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes do Catálogo Especializado de BINs da Bandeira Elo")
class EloBinCatalogTest {

    @ParameterizedTest(name = "Deve identificar prefixo conhecido da Elo: {0}")
    @ValueSource(strings = {
        "4011781234567890",
        "4011791234567890",
        "4389351234567890",
        "4576311234567890",
        "4576321234567890",
        "5041751234567890",
        "6277801234567890",
        "6362971234567890",
        "6363681234567890"
    })
    void deveIdentificarPrefixosExatos(String pan) {
        assertTrue(EloBinCatalog.isElo(pan));
    }

    @ParameterizedTest(name = "Deve identificar faixas dinâmicas da Elo: {0}")
    @ValueSource(strings = {
        "5066991234567890", // Limite inferior da faixa 506699-506778
        "5067781234567890", // Limite superior da faixa 506699-506778
        "5067001234567890", // Ponto médio da faixa 506699-506778
        "5090001234567890", // Limite inferior da faixa 509000-509999
        "6500311234567890", // Faixa 650031-650033
        "6550001234567890"  // Faixa 655000-655019
    })
    void deveIdentificarFaixasDinamicas(String pan) {
        assertTrue(EloBinCatalog.isElo(pan));
    }

    @ParameterizedTest(name = "Deve rejeitar números que não pertencem à bandeira Elo: {0}")
    @ValueSource(strings = {
        "4111111111111111", // Visa clássico
        "5555555555554444", // Mastercard
        "378282246310005",  // Amex (15 dígitos)
        "6062821234567890", // Hipercard
        "5066981234567890", // Logo abaixo da faixa Elo
        "5067791234567890"  // Logo acima da faixa Elo
    })
    void deveRejeitarOutrasBandeiras(String pan) {
        assertFalse(EloBinCatalog.isElo(pan));
    }

    @Test
    @DisplayName("Deve rejeitar nulo e tamanhos diferentes de 16")
    void deveRejeitarTamanhosDiferentes() {
        assertFalse(EloBinCatalog.isElo(null));
        assertFalse(EloBinCatalog.isElo("506700"));
        assertFalse(EloBinCatalog.isElo("50670012345678901"));
    }
}
