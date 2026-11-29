package io.github.julianachavespalm.cardgateway.domain.exception;

public class InvalidLuhnChecksumException extends RuntimeException {
    public InvalidLuhnChecksumException(String message) {
        super(message);
    }
}
