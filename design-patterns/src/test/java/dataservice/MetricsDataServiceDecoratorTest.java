package dataservice;

import dataservice.core.InMemoryDataService;
import dataservice.decorator.MetricsDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricsDataServiceDecoratorTest {
    private final CountingDataService delegate = new CountingDataService(new InMemoryDataService());
    private final Iterator<Long> ticks = List.of(100L, 130L, 200L, 250L, 300L, 310L).iterator();
    private final List<String> metrics = new ArrayList<>();
    private final MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(
            delegate,
            ticks::next,
            (operation, elapsedNanos) -> metrics.add(operation + "=" + elapsedNanos)
    );

    @Test
    void recordsElapsedTimeForEachOperation() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertTrue(service.deleteData("k"));

        assertEquals(List.of("save=30", "find=50", "delete=10"), metrics);
        assertEquals(3, delegate.calls());
        assertFalse(ticks.hasNext());
    }

    @Test
    void recordsMetricWhenDelegateFails() {
        delegate.fail = true;

        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> service.findDataByKey("k"));
        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> service.saveData("k", "v"));
        IllegalStateException e3 = assertThrows(IllegalStateException.class, () -> service.deleteData("k"));

        assertSame(delegate.error, e1);
        assertSame(delegate.error, e2);
        assertSame(delegate.error, e3);
        assertEquals(List.of("find=30", "save=50", "delete=10"), metrics);
        assertFalse(ticks.hasNext());
    }
}
