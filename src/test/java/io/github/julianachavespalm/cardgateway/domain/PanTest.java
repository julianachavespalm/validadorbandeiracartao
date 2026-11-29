package io.github.julianachavespalm.cardgateway.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes do Objeto de Valor Pan")
class PanTest {

    @Test
    @DisplayName("Deve construir Pan com sucesso a partir de número com espaços e traços")
    void deveConstruirPanHigienizado() {
        Pan pan = new Pan("4111 1111-1111 1111");
        assertEquals("4111111111111111", pan.getValue());
        assertEquals(CardBrand.VISA, pan.getBrand());
        assertTrue(pan.isLuhnValid());
        assertEquals("411111", pan.getBin());
        assertEquals("1111", pan.getLastFourDigits());
    }

    @ParameterizedTest(name = "Deve mascarar adequadamente o número {0} -> {1}")
    @CsvSource({
        "4111111111111111, 4111 11** **** 1111",
        "5067001234567890, 5067 00** **** 7890",
        "378282246310005, 3782 82** ***0 005"
    })
    void deveMascararConformePadraoPCI(String rawPan, String esperadoMascarado) {
        Pan pan = new Pan(rawPan);
        assertEquals(esperadoMascarado, pan.getMasked());
    }

    @Test
    @DisplayName("O método toString() deve retornar exclusivamente o valor mascarado")
    void toStringDeveRetornarMascarado() {
        Pan pan = new Pan("4111111111111111");
        assertEquals(pan.getMasked(), pan.toString());
        assertFalse(pan.toString().contains("4111111111111111"), "O toString jamais pode expor o PAN em claro.");
    }

    @ParameterizedTest(name = "Deve lançar exceção para número inválido: {0}")
    @ValueSource(strings = {
        "",
        "123",
        "411111111111111A",
        "12345678901234567890"
    })
    void deveLancarExcecaoParaEntradasInvalidas(String rawPan) {
        assertThrows(IllegalArgumentException.class, () -> new Pan(rawPan));
    }
}
