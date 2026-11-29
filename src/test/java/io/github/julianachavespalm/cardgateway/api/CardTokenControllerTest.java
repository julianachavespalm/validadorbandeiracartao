package io.github.julianachavespalm.cardgateway.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.julianachavespalm.cardgateway.api.dto.TokenizeCardRequest;
import io.github.julianachavespalm.cardgateway.application.TokenizeCardUseCase;
import io.github.julianachavespalm.cardgateway.domain.CardTokenVault;
import io.github.julianachavespalm.cardgateway.infrastructure.persistence.RedisCardTokenVault;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Testes do Controlador de Tokenização e Validação de Cartões")
class CardTokenControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        CardTokenVault vault = new RedisCardTokenVault(null);
        TokenizeCardUseCase useCase = new TokenizeCardUseCase(vault);
        CardTokenController controller = new CardTokenController(useCase);
        GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(exceptionHandler)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("Deve responder 200 OK no endpoint de health-check")
    void deveResponderHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/cards/health-check"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("UP")))
            .andExpect(jsonPath("$.service", is("card-tokenization-gateway")));
    }

    @Test
    @DisplayName("Deve tokenizar cartão válido e retornar 201 Created com payload RFC 7807 compatível")
    void deveTokenizarCartaoValido() throws Exception {
        TokenizeCardRequest request = new TokenizeCardRequest(
            "JULIANA C PALM",
            "4111111111111111",
            12,
            2029,
            "123"
        );

        mockMvc.perform(post("/api/v1/cards/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.cardToken", notNullValue()))
            .andExpect(jsonPath("$.brand", is("VISA")))
            .andExpect(jsonPath("$.maskedPan", is("4111 11** **** 1111")))
            .andExpect(jsonPath("$.luhnValid", is(true)))
            .andExpect(jsonPath("$.tokenTtlSeconds", is(900)));
    }

    @Test
    @DisplayName("Deve retornar 422 Unprocessable Entity quando o checksum de Luhn for inválido")
    void deveRetornar422ParaLuhnInvalido() throws Exception {
        TokenizeCardRequest request = new TokenizeCardRequest(
            "JULIANA C PALM",
            "4111111111111112",
            12,
            2029,
            "123"
        );

        mockMvc.perform(post("/api/v1/cards/tokenize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.title", is("Dígito verificador inválido")))
            .andExpect(jsonPath("$.status", is(422)));
    }
}
