package srvimobiliaria.com.br.adapters.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

public class AttemptCounter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int maxAttempts;
    private final Duration window;
    private final Clock clock;
    private final ConcurrentHashMap<String, Window> attempts = new ConcurrentHashMap<>();

    public AttemptCounter(int maxAttempts, Duration window, Clock clock) {
        this.maxAttempts = maxAttempts;
        this.window = window;
        this.clock = clock;
    }

    public boolean isBlocked(String key) {
        Window current = attempts.get(key);
        return current != null && !isExpired(current) && current.count() >= maxAttempts;
    }

    public void increment(String key) {
        cleanupIfNeeded();
        attempts.compute(key, (k, current) -> {
            if (current == null || isExpired(current)) {
                return new Window(clock.instant(), 1);
            }
            int count = current.count() + 1;
            // Ao atingir o limite a janela recomeça, então o bloqueio dura a janela inteira.
            return new Window(count >= maxAttempts ? clock.instant() : current.start(), count);
        });
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    public long getWindowSeconds() {
        return window.toSeconds();
    }

    private boolean isExpired(Window current) {
        return !clock.instant().isBefore(current.start().plus(window));
    }

    private void cleanupIfNeeded() {
        if (attempts.size() > CLEANUP_THRESHOLD) {
            attempts.values().removeIf(this::isExpired);
        }
    }

    private record Window(Instant start, int count) {
    }
}
