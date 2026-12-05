package srvimobiliaria.com.br.domain.interfaces.security;

public interface PasswordEncoder {
    String encode(String password);

    boolean matches(String password, String encodedPassword);
}
