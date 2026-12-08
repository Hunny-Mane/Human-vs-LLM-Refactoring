package org.apache.flink.runtime.executiongraph.failover;

import org.apache.flink.runtime.executiongraph.failover.ExponentialDelayRestartBackoffTimeStrategy.ExponentialDelayRestartBackoffTimeStrategyFactory;
import org.apache.flink.util.clock.ManualClock;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link ExponentialDelayRestartBackoffTimeStrategy}. */
class ExponentialDelayRestartBackoffTimeStrategyTest {

    private final Exception failure = new Exception();

    @Test
    void testMaxAttempts() {
        int maxAttempts = 13;
        long maxBackoffMS = 3L;
        final ManualClock clock = new ManualClock();
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, 1L, maxBackoffMS, 1.2, 10L, 0.25, maxAttempts);

        for (int i = 0; i <= maxAttempts; i++) {
            assertThat(restartStrategy.canRestart()).isTrue();
            restartStrategy.notifyFailure(failure);
            clock.advanceTime(Duration.ofMillis(maxBackoffMS + 1));
        }
        assertThat(restartStrategy.canRestart()).isFalse();
    }

    @Test
    void testNotCallNotifyFailure() {
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        new ManualClock(), 42L, 45L, 2.0, 8L, 0, 10);

        assertThatThrownBy(restartStrategy::getBackoffTime)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Please call notifyFailure first.");
    }

    @Test
    void testInitialBackoff() {
        long initialBackoffMS = 42L;
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        new ManualClock(), initialBackoffMS, 45L, 2.0, 8L, 0, Integer.MAX_VALUE);

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(initialBackoffMS);
    }

    @Test
    void testMaxBackoff() {
        final long maxBackoffMS = 6L;
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        new ManualClock(), 1L, maxBackoffMS, 2.0, 8L, 0.25, Integer.MAX_VALUE);

        for (int i = 0; i < 10; i++) {
            restartStrategy.notifyFailure(failure);
            assertThat(restartStrategy.getBackoffTime()).isLessThanOrEqualTo(maxBackoffMS);
        }
    }

    @Test
    void testResetBackoff() {
        final long initialBackoffMS = 1L;
        final long resetBackoffThresholdMS = 8L;
        final ManualClock clock = new ManualClock();

        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, initialBackoffMS, 5L, 2.0, resetBackoffThresholdMS, 0.25, Integer.MAX_VALUE);

        restartStrategy.notifyFailure(failure);

        clock.advanceTime(resetBackoffThresholdMS + restartStrategy.getBackoffTime() - 1, TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).as("Backoff should be increased").isEqualTo(2L);

        clock.advanceTime(resetBackoffThresholdMS + restartStrategy.getBackoffTime(), TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).as("Backoff should be reset").isEqualTo(initialBackoffMS);
    }

    @Test
    void testBackoffMultiplier() {
        long initialBackoffMS = 4L;
        long maxBackoffMS = 300L;
        ManualClock clock = new ManualClock();
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, initialBackoffMS, maxBackoffMS, 2.3, Integer.MAX_VALUE, 0, 10);

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(4L);
        clock.advanceTime(Duration.ofMillis(maxBackoffMS + 1));

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(9L);
        clock.advanceTime(Duration.ofMillis(maxBackoffMS + 1));

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(21L);
    }

    @Test
    void testJitter() throws Exception {
        final long initialBackoffMS = 2L;
        final long maxBackoffMS = 7L;
        ManualClock clock = new ManualClock();
        final ExponentialDelayRestartBackoffTimeStrategyFactory factory =
                new ExponentialDelayRestartBackoffTimeStrategyFactory(
                        clock, initialBackoffMS, maxBackoffMS, 2.0, Integer.MAX_VALUE, 0.25, Integer.MAX_VALUE);

        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 2, 3L, 4L, 5L);
        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 3, 6L, 7L);
        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 4, 7L);
    }

    @Test
    void testJitterNoHigherThanMax() throws Exception {
        long maxBackoffMS = 7L;
        ManualClock clock = new ManualClock();
        final ExponentialDelayRestartBackoffTimeStrategyFactory factory =
                new ExponentialDelayRestartBackoffTimeStrategyFactory(
                        clock, 1L, maxBackoffMS, 2.0, Integer.MAX_VALUE, 1.0, Integer.MAX_VALUE);

        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 1, 1L, 2L);
        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 2, 1L, 2L, 3L, 4L);
        assertCorrectRandomRangeWithFailureCount(factory, clock, maxBackoffMS + 1, 3, 1L, 2L, 3L, 4L, 5L, 6L, 7L);
    }

    private void assertCorrectRandomRangeWithFailureCount(
            ExponentialDelayRestartBackoffTimeStrategyFactory factory,
            ManualClock clock,
            long advanceMsEachFailure,
            int failureCount,
            Long... expectedNumbers) throws Exception {
        assertCorrectRandomRange(() -> {
            RestartBackoffTimeStrategy strategy = factory.create();
            for (int i = 0; i < failureCount; i++) {
                clock.advanceTime(Duration.ofMillis(advanceMsEachFailure));
                strategy.notifyFailure(failure);
            }
            return strategy.getBackoffTime();
        }, expectedNumbers);
    }

    @Test
    void testMultipleSettings() {
        ManualClock clock = new ManualClock();
        final long initialBackoffMS = 1L;
        final long maxBackoffMS = 9L;
        final long resetBackoffThresholdMS = 80L;

        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, initialBackoffMS, maxBackoffMS, 2.0, resetBackoffThresholdMS, 0.25, Integer.MAX_VALUE);

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(initialBackoffMS);

        clock.advanceTime(resetBackoffThresholdMS + 1, TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(initialBackoffMS);

        clock.advanceTime(4, TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(2L);

        clock.advanceTime(resetBackoffThresholdMS + 10, TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isOne();
        clock.advanceTime(Duration.ofMillis(maxBackoffMS + 1));

        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.getBackoffTime()).isEqualTo(2L);
    }

    @Test
    void testMergeMultipleExceptionsIntoOneAttempt() {
        ManualClock clock = new ManualClock();
        long initialBackoffMS = 2L;
        double backoffMultiplier = 2.0d;
        final long maxBackoffMS = 6L;

        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, initialBackoffMS, maxBackoffMS, backoffMultiplier, 80L, 0.d, 3);

        long currentBackOffMs = initialBackoffMS;
        checkMultipleExceptionsAreMerged(clock, currentBackOffMs, restartStrategy);

        clock.advanceTime(1, TimeUnit.MILLISECONDS);
        currentBackOffMs *= backoffMultiplier;
        checkMultipleExceptionsAreMerged(clock, currentBackOffMs, restartStrategy);

        clock.advanceTime(1, TimeUnit.MILLISECONDS);
        currentBackOffMs = maxBackoffMS;
        checkMultipleExceptionsAreMerged(clock, currentBackOffMs, restartStrategy);

        clock.advanceTime(1, TimeUnit.MILLISECONDS);
        restartStrategy.notifyFailure(failure);
        assertThat(restartStrategy.canRestart()).isFalse();
    }

    @Test
    void testMergingExceptionsWorksWithResetting() {
        ManualClock clock = new ManualClock();
        final ExponentialDelayRestartBackoffTimeStrategy restartStrategy =
                new ExponentialDelayRestartBackoffTimeStrategy(
                        clock, 2L, 6L, 2.0d, 80L, 0.d, 3);

        for (int i = 0; i < 10; i++) {
            checkMultipleExceptionsAreMerged(clock, 2L, restartStrategy);
            clock.advanceTime(1, TimeUnit.MILLISECONDS);
            checkMultipleExceptionsAreMerged(clock, 4L, restartStrategy);
            clock.advanceTime(1, TimeUnit.MILLISECONDS);
            checkMultipleExceptionsAreMerged(clock, 6L, restartStrategy);
            clock.advanceTime(80, TimeUnit.MILLISECONDS);
        }
    }

    private void checkMultipleExceptionsAreMerged(
            ManualClock clock,
            long expectedBackoffMS,
            ExponentialDelayRestartBackoffTimeStrategy restartStrategy) {
        for (int advanceMs = 0; advanceMs < expectedBackoffMS; advanceMs++) {
            for (int i = 0; i < 10; i++) {
                restartStrategy.notifyFailure(failure);
                assertThat(restartStrategy.getBackoffTime()).isEqualTo(expectedBackoffMS - advanceMs);
            }
            clock.advanceTime(1, TimeUnit.MILLISECONDS);
        }
    }

    private void assertCorrectRandomRange(Callable<Long> numberGenerator, Long... expectedNumbers) throws Exception {
        Set<Long> generatedNumbers = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            generatedNumbers.add(numberGenerator.call());
        }
        assertThat(generatedNumbers).isEqualTo(new HashSet<>(Arrays.asList(expectedNumbers)));
    }
}