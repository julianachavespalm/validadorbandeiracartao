package io.github.julianachavespalm.cardgateway.domain;

import java.util.Optional;

/**
 * Porta de saída para armazenamento seguro de tokens de cartão com tempo de vida limitado.
 */
public interface CardTokenVault {

    void save(CardToken token, Pan pan, ExpirationDate expiration, HolderName holder, int ttlSeconds);

    Optional<TokenizedCard> findByToken(CardToken token);
}
