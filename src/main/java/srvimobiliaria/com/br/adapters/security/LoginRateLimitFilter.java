package srvimobiliaria.com.br.adapters.security;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import srvimobiliaria.com.br.application.exceptions.TooManyLoginAttemptsException;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;

@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/auth/login";

    @Value("${app.auth.login.max-requests-per-ip-per-minute:100}")
    private int maxRequests;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;

    private AttemptCounter counter;

    @PostConstruct
    void init() {
        this.counter = new AttemptCounter(maxRequests, Duration.ofMinutes(1), Clock.systemUTC());
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod()) && LOGIN_PATH.equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String ip = request.getRemoteAddr();

        if (counter.isBlocked(ip)) {
            resolver.resolveException(request, response, null,
                    new TooManyLoginAttemptsException(counter.getWindowSeconds()));
            return;
        }

        counter.increment(ip);
        chain.doFilter(request, response);
    }
}
