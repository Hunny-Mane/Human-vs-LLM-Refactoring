package org.apache.commons.lang3.concurrent;

import org.apache.commons.lang3.ThreadUtils;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A concrete implementation of BackgroundInitializer for testing purposes.
 */
public class BackgroundInitializerTestImpl extends BackgroundInitializer<Integer> {
    Exception ex;
    boolean shouldSleep;
    final CountDownLatch latch = new CountDownLatch(1);
    boolean waitForLatch = false;
    final AtomicInteger initializeCalls = new AtomicInteger();

    public BackgroundInitializerTestImpl() {}

    public BackgroundInitializerTestImpl(final ExecutorService exec) {
        super(exec);
    }

    public void enableLatch() {
        waitForLatch = true;
    }

    public void releaseLatch() {
        latch.countDown();
    }

    @Override
    protected Integer initialize() throws Exception {
        if (ex != null) {
            throw ex;
        }
        if (shouldSleep) {
            ThreadUtils.sleep(Duration.ofMinutes(1));
        }
        if (waitForLatch) {
            latch.await();
        }
        return initializeCalls.incrementAndGet();
    }

    public int getInitializeCalls() {
        return initializeCalls.get();
    }
}