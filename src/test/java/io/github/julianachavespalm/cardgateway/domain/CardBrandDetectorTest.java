package io.github.julianachavespalm.cardgateway.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Testes do Detector Determinístico de Bandeiras de Cartão")
class CardBrandDetectorTest {

    @ParameterizedTest(name = "Cartão {0} deve ser detectado como {1}")
    @CsvSource({
        "5067001234567890, ELO",
        "4011781234567890, ELO",
        "6062821234567890, HIPERCARD",
        "3841123456789012, HIPERCARD",
        "4111111111111111, VISA",
        "5123456789012345, MASTERCARD",
        "5523456789012345, MASTERCARD",
        "2221001234567890, MASTERCARD",
        "378282246310005, AMERICAN_EXPRESS",
        "348282246310005, AMERICAN_EXPRESS",
        "36123456789012, DINERS_CLUB",
        "30012345678901, DINERS_CLUB",
        "6011123456789012, DISCOVER",
        "3528123456789012, JCB",
        "1234567890123456, DESCONHECIDA"
    })
    void deveDetectarBandeirasCorretamente(String pan, CardBrand esperado) {
        CardBrand resultado = CardBrandDetector.detect(pan);
        assertEquals(esperado, resultado);
    }
}
