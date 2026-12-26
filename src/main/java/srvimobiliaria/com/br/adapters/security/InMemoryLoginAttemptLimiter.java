package srvimobiliaria.com.br.adapters.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import srvimobiliaria.com.br.domain.interfaces.security.LoginAttemptLimiter;

import java.time.Clock;
import java.time.Duration;

// Contagem em memória: zera ao reiniciar e não é compartilhada entre instâncias.
@Component
public class InMemoryLoginAttemptLimiter implements LoginAttemptLimiter {

    @Value("${app.auth.login.max-attempts:5}")
    private int maxAttempts;

    @Value("${app.auth.login.block-minutes:15}")
    private long blockMinutes;

    private AttemptCounter counter;

    @PostConstruct
    void init() {
        this.counter = new AttemptCounter(maxAttempts, Duration.ofMinutes(blockMinutes), Clock.systemUTC());
    }

    @Override
    public boolean isBlocked(String key) {
        return counter.isBlocked(key);
    }

    @Override
    public void registerFailure(String key) {
        counter.increment(key);
    }

    @Override
    public void reset(String key) {
        counter.reset(key);
    }

    @Override
    public long getBlockSeconds() {
        return counter.getWindowSeconds();
    }
}
