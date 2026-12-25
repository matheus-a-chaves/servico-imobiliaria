package srvimobiliaria.com.br.domain.interfaces.security;

public interface LoginAttemptLimiter {

    boolean isBlocked(String key);

    void registerFailure(String key);

    void reset(String key);

    long getBlockSeconds();
}
