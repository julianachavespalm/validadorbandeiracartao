package io.github.julianachavespalm.cardgateway.domain.exception;

public class CardExpiredException extends RuntimeException {
    public CardExpiredException(String message) {
        super(message);
    }
}
