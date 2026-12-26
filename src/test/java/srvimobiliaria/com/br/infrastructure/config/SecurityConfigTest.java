package srvimobiliaria.com.br.infrastructure.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import srvimobiliaria.com.br.domain.interfaces.security.TokenProvider;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;

@SpringBootTest
class SecurityConfigTest {

    private static final String PROTECTED = "/api/imoveis";
    private static final String CLAIMS =
            "{\"iss\":\"imobiliaria\",\"sub\":\"1\",\"email\":\"admin@example.com\",\"iat\":1,\"exp\":4102444800}";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TokenProvider tokenProvider;

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.issuer}")
    private String issuer;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private static String base64Url(String json) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static MockHttpServletRequestBuilder withToken(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private void assertUnauthorized(MockHttpServletRequestBuilder request) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("MSE006"));
    }

    @Test
    @DisplayName("deve exigir login em rota protegida sem token")
    void shouldRequireTokenOnProtectedRoute() throws Exception {
        assertUnauthorized(get(PROTECTED));
    }

    @Test
    @DisplayName("deve exigir login para criar conta")
    void shouldRequireTokenToCreateAccount() throws Exception {
        assertUnauthorized(post("/accounts/create").contentType(MediaType.APPLICATION_JSON).content("{}"));
    }

    @Test
    @DisplayName("deve recusar token com assinatura falsa")
    void shouldRejectForgedSignature() throws Exception {
        String token = base64Url("{\"alg\":\"HS256\"}") + "." + base64Url(CLAIMS) + ".assinaturaFalsa";
        assertUnauthorized(withToken(get(PROTECTED), token));
    }

    @Test
    @DisplayName("deve recusar token sem assinatura (alg none)")
    void shouldRejectAlgNone() throws Exception {
        String token = base64Url("{\"alg\":\"none\"}") + "." + base64Url(CLAIMS) + ".";
        assertUnauthorized(withToken(get(PROTECTED), token));
    }

    @Test
    @DisplayName("deve recusar texto que não é JWT")
    void shouldRejectGarbage() throws Exception {
        assertUnauthorized(withToken(get(PROTECTED), "abc123"));
    }

    @Test
    @DisplayName("deve recusar token verdadeiro com os dados adulterados")
    void shouldRejectTamperedToken() throws Exception {
        String[] parts = tokenProvider.generateToken(buildAccount()).split("\\.");
        String tampered = parts[0] + "." + base64Url(CLAIMS) + "." + parts[2];
        assertUnauthorized(withToken(get(PROTECTED), tampered));
    }

    @Test
    @DisplayName("deve recusar token vencido")
    void shouldRejectExpiredToken() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("1")
                .issuedAt(now.minusSeconds(7200))
                .expiresAt(now.minusSeconds(3600))
                .build();
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        String expired = new NimbusJwtEncoder(new ImmutableSecret<>(key))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        assertUnauthorized(withToken(get(PROTECTED), expired));
    }

    @Test
    @DisplayName("deve aceitar token válido (rota inexistente responde 404, não 401)")
    void shouldAcceptValidToken() throws Exception {
        mockMvc.perform(withToken(get(PROTECTED), tokenProvider.generateToken(buildAccount())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("deve manter /auth público mesmo com token inválido no cabeçalho")
    void shouldKeepAuthPublic() throws Exception {
        mockMvc.perform(withToken(post("/auth/login"), "abc123").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
