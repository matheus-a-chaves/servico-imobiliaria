package laminapro.com.br.adapters.security;

import laminapro.com.br.domain.interfaces.security.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoder {

    final int NUM_STRENGTH = 12;

    private final BCryptPasswordEncoder bCrypt = new BCryptPasswordEncoder(NUM_STRENGTH);

    @Override
    public String encode(String password) {
        return toBase64(bCrypt.encode(password));
    }

    @Override
    public boolean matches(String password, String encodedPassword) {
        return bCrypt.matches(password, base64Decode(encodedPassword));
    }

    private String toBase64(final String password) {
        return Base64.getEncoder().encodeToString(password.getBytes());
    }

    private String base64Decode(final String password) {
        return new String(Base64.getMimeDecoder().decode(password));
    }
}
