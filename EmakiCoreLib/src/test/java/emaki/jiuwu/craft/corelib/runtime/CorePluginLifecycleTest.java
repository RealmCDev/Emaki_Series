package emaki.jiuwu.craft.corelib.runtime;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class CorePluginLifecycleTest {
    @Test
    void disableReturnsOnlyAfterFinalizationAndReportsOriginalFailure() {
        var cause = new IllegalStateException("write failed");
        var calls = new AtomicInteger();
        var lifecycle = new CorePluginLifecycle(() -> {
            calls.incrementAndGet();
            return CompletableFuture.failedFuture(cause);
        });
        var report = lifecycle.shutdown(2, TimeUnit.SECONDS);
        assertEquals(CorePluginLifecycle.State.CLOSED, lifecycle.state());
        assertFalse(report.clean());
        assertSame(cause, report.fileFailures().getFirst());
        assertSame(report, lifecycle.shutdownAsync(1, TimeUnit.SECONDS).join());
        assertEquals(1, calls.get());
    }

    @Test
    void pendingStageTimesOutWithoutReportingSuccess() {
        var lifecycle = new CorePluginLifecycle(CompletableFuture::new);
        var report = lifecycle.shutdown(100, TimeUnit.MILLISECONDS);
        assertFalse(report.clean());
        assertInstanceOf(TimeoutException.class, report.fileFailures().getFirst());
        assertEquals(CorePluginLifecycle.State.CLOSED, lifecycle.state());
    }

    @Test
    void joinsExistingFinalizerWithoutHoldingLifecycleMonitor() {
        var gate = new CompletableFuture<Void>();
        var lifecycle = new CorePluginLifecycle(() -> gate);
        var started = lifecycle.shutdownAsync(2, TimeUnit.SECONDS);
        gate.complete(null);
        var report = lifecycle.shutdown(2, TimeUnit.SECONDS);
        assertTrue(report.clean());
        assertSame(report, started.join());
    }
}
