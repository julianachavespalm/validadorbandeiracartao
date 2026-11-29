package io.github.julianachavespalm.cardgateway.api;

import io.github.julianachavespalm.cardgateway.domain.exception.CardExpiredException;
import io.github.julianachavespalm.cardgateway.domain.exception.InvalidLuhnChecksumException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

/**
 * Tratador global de exceções formatando respostas em estrita conformidade com o padrão RFC 7807 (Problem Details).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidLuhnChecksumException.class)
    public ProblemDetail handleInvalidLuhn(InvalidLuhnChecksumException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNPROCESSABLE_ENTITY,
            ex.getMessage()
        );
        problem.setType(URI.create("https://afrobank.com/errors/invalid-card-checksum"));
        problem.setTitle("Dígito verificador inválido");
        problem.setInstance(URI.create("/api/v1/cards/tokenize"));
        return problem;
    }

    @ExceptionHandler(CardExpiredException.class)
    public ProblemDetail handleCardExpired(CardExpiredException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.UNPROCESSABLE_ENTITY,
            ex.getMessage()
        );
        problem.setType(URI.create("https://afrobank.com/errors/card-expired"));
        problem.setTitle("Cartão expirado");
        problem.setInstance(URI.create("/api/v1/cards/tokenize"));
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining("; "));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setType(URI.create("https://afrobank.com/errors/validation-error"));
        problem.setTitle("Parâmetros de entrada inválidos");
        problem.setInstance(URI.create("/api/v1/cards/tokenize"));
        return problem;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setType(URI.create("https://afrobank.com/errors/invalid-argument"));
        problem.setTitle("Argumento inválido");
        return problem;
    }
}
