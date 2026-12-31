package srvimobiliaria.com.br.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

// Servidor real: o MockMvc não encaminha erros para /error, então não pegaria esse caso.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SecurityErrorDispatchTest {

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private int post(String path, String contentType, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test
    @DisplayName("deve manter 400 em /auth/login com corpo inválido, sem virar 401")
    void shouldKeepBadRequestOnPublicRoute() throws Exception {
        assertThat(post("/auth/login", "application/json", "{}")).isEqualTo(400);
    }

    @Test
    @DisplayName("deve manter 415 em /auth/login com XML, sem virar 401")
    void shouldKeepUnsupportedMediaTypeOnPublicRoute() throws Exception {
        assertThat(post("/auth/login", "application/xml", "<x/>")).isEqualTo(415);
    }

    @Test
    @DisplayName("deve continuar exigindo login em rota protegida")
    void shouldStillRequireLoginOnProtectedRoute() throws Exception {
        assertThat(post("/accounts/create", "application/json", "{}")).isEqualTo(401);
    }
}
