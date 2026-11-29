package io.github.julianachavespalm.cardgateway.api;

import io.github.julianachavespalm.cardgateway.api.dto.TokenizeCardRequest;
import io.github.julianachavespalm.cardgateway.api.dto.TokenizeCardResponse;
import io.github.julianachavespalm.cardgateway.application.TokenizeCardUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/cards")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.OPTIONS})
public class CardTokenController {

    private final TokenizeCardUseCase tokenizeCardUseCase;

    public CardTokenController(TokenizeCardUseCase tokenizeCardUseCase) {
        this.tokenizeCardUseCase = tokenizeCardUseCase;
    }

    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeCardResponse> tokenize(@Valid @RequestBody TokenizeCardRequest request) {
        TokenizeCardResponse response = tokenizeCardUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/health-check")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "card-tokenization-gateway",
            "version", "2.0.0",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
