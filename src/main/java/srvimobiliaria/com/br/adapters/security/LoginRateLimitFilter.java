package srvimobiliaria.com.br.adapters.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/auth/login";

    private final AttemptCounter counter;

    public LoginRateLimitFilter(@Value("${app.auth.login.max-requests-per-ip-per-minute:100}") int maxRequests) {
        this.counter = new AttemptCounter(maxRequests, Duration.ofMinutes(1), Clock.systemUTC());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && LOGIN_PATH.equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Usa o IP da conexão; X-Forwarded-For só deve ser lido atrás de um proxy confiável.
        String ip = request.getRemoteAddr();

        if (counter.isBlocked(ip)) {
            writeTooManyRequests(response);
            return;
        }

        counter.increment(ip);
        chain.doFilter(request, response);
    }

    private void writeTooManyRequests(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(counter.getWindowSeconds()));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"status\":429,\"error\":{\"code\":\"%s\",\"message\":\"%s\"}}".formatted(
                ErrorMessagesEnum.MSE008.getCode(),
                ErrorMessagesEnum.MSE008.getMessage()
        ));
    }
}
