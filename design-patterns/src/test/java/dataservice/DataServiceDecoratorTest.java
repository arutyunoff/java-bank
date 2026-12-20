package dataservice;

import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;
import org.junit.jupiter.api.Test;

import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DataServiceDecoratorTest {
    private final LogSink logSink = message -> {
    };
    private final MetricSink metricSink = (operation, elapsedNanos) -> {
    };
    private final LongSupplier nanoTime = () -> 0;

    @Test
    void decoratorsRejectNullDelegate() {
        assertThrows(NullPointerException.class, () -> new ValidationDataServiceDecorator(null));
        assertThrows(NullPointerException.class,
                () -> new CachingDataServiceDecorator(null, CachePolicies.allResults()));
        assertThrows(NullPointerException.class, () -> new LoggingDataServiceDecorator(null, logSink));
        assertThrows(NullPointerException.class, () -> new MetricsDataServiceDecorator(null, nanoTime, metricSink));
        assertThrows(NullPointerException.class, () -> new ObservableDataServiceDecorator(null));
    }
}
