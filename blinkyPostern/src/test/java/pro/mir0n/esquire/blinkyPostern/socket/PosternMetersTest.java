package pro.mir0n.esquire.blinkyPostern.socket;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PosternMetersTest {

    @Test
    @DisplayName("the command's span is current while the outer timer records, and ends after it")
    void outerRecordsInsideTheSpan() {
        MeterRegistry registry = mock(MeterRegistry.class, RETURNS_DEEP_STUBS);
        Timer timer = mock(Timer.class);
        when(registry.timer(eq("esq.postern.outer"), anyString(), anyString())).thenReturn(timer);
        Tracer tracer = mock(Tracer.class);
        Tracer.SpanInScope scope = mock(Tracer.SpanInScope.class);
        Span span = mock(Span.class);
        when(tracer.withSpan(span)).thenReturn(scope);

        new PosternMeters(registry, tracer).answered("esq-acct", 200, System.currentTimeMillis(), span);

        InOrder order = inOrder(tracer, timer, scope, span);
        order.verify(tracer).withSpan(span);
        order.verify(timer).record(anyLong(), eq(TimeUnit.MILLISECONDS));
        order.verify(scope).close();
        order.verify(span).end();
    }

    @Test
    @DisplayName("an answer without a span is still timed")
    void outerRecordsWithoutASpan() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();

        new PosternMeters(registry, mock(Tracer.class)).answered("bad-frame", 400, System.currentTimeMillis(), null);

        assertEquals(1, registry.get("esq.postern.outer").timer().count());
    }
}
