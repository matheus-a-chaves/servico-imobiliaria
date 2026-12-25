package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class AttemptCounterTest {

    private static final String KEY = "carlos@example.com";

    private MutableClock clock;
    private AttemptCounter counter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-24T10:00:00Z"));
        counter = new AttemptCounter(3, Duration.ofMinutes(15), clock);
    }

    @Test
    @DisplayName("deve bloquear ao atingir o limite de tentativas")
    void shouldBlockWhenLimitReached() {
        counter.increment(KEY);
        counter.increment(KEY);
        assertThat(counter.isBlocked(KEY)).isFalse();

        counter.increment(KEY);
        assertThat(counter.isBlocked(KEY)).isTrue();
    }

    @Test
    @DisplayName("deve manter o bloqueio pela janela inteira a partir da última tentativa")
    void shouldKeepBlockForWholeWindow() {
        counter.increment(KEY);
        clock.advance(Duration.ofMinutes(14));
        counter.increment(KEY);
        counter.increment(KEY);

        clock.advance(Duration.ofMinutes(14));
        assertThat(counter.isBlocked(KEY)).isTrue();

        clock.advance(Duration.ofMinutes(1));
        assertThat(counter.isBlocked(KEY)).isFalse();
    }

    @Test
    @DisplayName("deve recomeçar a contagem quando a janela expirar")
    void shouldRestartCountAfterWindow() {
        counter.increment(KEY);
        counter.increment(KEY);
        clock.advance(Duration.ofMinutes(15));

        counter.increment(KEY);
        assertThat(counter.isBlocked(KEY)).isFalse();
    }

    @Test
    @DisplayName("deve liberar a chave ao resetar")
    void shouldUnblockOnReset() {
        counter.increment(KEY);
        counter.increment(KEY);
        counter.increment(KEY);

        counter.reset(KEY);
        assertThat(counter.isBlocked(KEY)).isFalse();
    }

    @Test
    @DisplayName("deve contar cada chave separadamente")
    void shouldCountKeysSeparately() {
        counter.increment(KEY);
        counter.increment(KEY);
        counter.increment(KEY);

        assertThat(counter.isBlocked("outro@example.com")).isFalse();
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
