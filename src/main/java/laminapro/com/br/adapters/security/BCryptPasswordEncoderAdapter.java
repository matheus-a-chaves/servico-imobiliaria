package laminapro.com.br.adapters.security;

import laminapro.com.br.domain.interfaces.security.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder.BCryptVersion;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Component
public class BCryptPasswordEncoderAdapter implements PasswordEncoder {

    private static final int STRENGTH = 10;
    private static final HexFormat HEX = HexFormat.of();

    private final BCryptPasswordEncoder bCrypt = new BCryptPasswordEncoder(BCryptVersion.$2B, STRENGTH);

    @Override
    public String encode(String password) {
        return toHex(bCrypt.encode(password));
    }

    @Override
    public boolean matches(String password, String encodedPassword) {
        try {
            return bCrypt.matches(password, fromHex(encodedPassword));
        } catch (RuntimeException e) {
            return false;
        }
    }

    private String toHex(final String hash) {
        return HEX.formatHex(hash.getBytes(StandardCharsets.UTF_8));
    }

    private String fromHex(final String hex) {
        return new String(HEX.parseHex(hex.trim()), StandardCharsets.UTF_8);
    }
}
