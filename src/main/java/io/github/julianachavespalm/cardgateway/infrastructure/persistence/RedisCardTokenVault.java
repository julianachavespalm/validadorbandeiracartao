package io.github.julianachavespalm.cardgateway.infrastructure.persistence;

import io.github.julianachavespalm.cardgateway.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class RedisCardTokenVault implements CardTokenVault {

    private static final Logger log = LoggerFactory.getLogger(RedisCardTokenVault.class);
    private static final String KEY_PREFIX = "afrobank:card_token:";

    private final StringRedisTemplate redisTemplate;
    private final Map<String, TokenizedCard> inMemoryFallback = new ConcurrentHashMap<>();

    public RedisCardTokenVault(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void save(CardToken token, Pan pan, ExpirationDate expiration, HolderName holder, int ttlSeconds) {
        TokenizedCard card = new TokenizedCard(
            token,
            pan.getMasked(),
            pan.getBrand(),
            expiration.toIsoEndOfMonth(),
            Instant.now()
        );

        String key = KEY_PREFIX + token.value();

        if (redisTemplate != null) {
            try {
                String serialized = card.token().value() + "|" + card.maskedPan() + "|" + card.brand().name() + "|" + card.expiresAt();
                redisTemplate.opsForValue().set(key, serialized, ttlSeconds, TimeUnit.SECONDS);
                log.info("Token de cartão registrado no Redis com sucesso. Token: {}, Bandeira: {}", token.value(), card.brand());
                return;
            } catch (Exception e) {
                log.warn("Falha de comunicação com Redis. Utilizando armazenamento temporário em memória defensiva: {}", e.getMessage());
            }
        }

        inMemoryFallback.put(key, card);
        log.info("Token de cartão registrado em memória temporária. Token: {}, Bandeira: {}", token.value(), card.brand());
    }

    @Override
    public Optional<TokenizedCard> findByToken(CardToken token) {
        String key = KEY_PREFIX + token.value();

        if (redisTemplate != null) {
            try {
                String value = redisTemplate.opsForValue().get(key);
                if (value != null) {
                    String[] parts = value.split("\\|");
                    return Optional.of(new TokenizedCard(
                        token,
                        parts[1],
                        CardBrand.valueOf(parts[2]),
                        parts[3],
                        Instant.now()
                    ));
                }
            } catch (Exception e) {
                log.warn("Erro ao consultar Redis para token {}: {}", token.value(), e.getMessage());
            }
        }

        return Optional.ofNullable(inMemoryFallback.get(key));
    }
}
