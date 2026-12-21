package srvimobiliaria.com.br.domain.interfaces.security;

public interface RefreshTokenProvider {
    String generate();

    String hash(String refreshToken);

    long getExpirationInSeconds();
}
