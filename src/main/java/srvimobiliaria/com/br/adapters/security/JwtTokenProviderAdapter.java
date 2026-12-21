package srvimobiliaria.com.br.adapters.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.domain.interfaces.security.TokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class JwtTokenProviderAdapter implements TokenProvider {

    private static final String ISSUER = "imobiliaria";
    private static final int MIN_SECRET_BYTES = 32;

    private final JwtEncoder jwtEncoder;
    private final long expirationInSeconds;

    public JwtTokenProviderAdapter(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") long expirationInSeconds
    ) {
        byte[] secretBytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET deve ter pelo menos " + MIN_SECRET_BYTES + " bytes.");
        }
        SecretKey key = new SecretKeySpec(secretBytes, "HmacSHA256");
        this.jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.expirationInSeconds = expirationInSeconds;
    }

    @Override
    public String generateToken(Account account) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(account.getUuid()))
                .claim("email", account.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationInSeconds))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public long getExpirationInSeconds() {
        return expirationInSeconds;
    }
}
