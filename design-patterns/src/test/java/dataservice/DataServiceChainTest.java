package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataServiceChainTest {
    private final InMemoryDataService storage = new InMemoryDataService();
    private final CountingDataService counting = new CountingDataService(storage);
    private final List<String> logs = new ArrayList<>();
    private final List<String> metrics = new ArrayList<>();
    private final List<DataEvent> events = new ArrayList<>();
    private long now;
    private DataService service;

    @BeforeEach
    void setUp() {
        DataService cached = new CachingDataServiceDecorator(counting, CachePolicies.presentResultsOnly());
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                this::tick,
                                (operation, elapsedNanos) -> metrics.add(operation + "=" + elapsedNanos)
                        ),
                        logs::add
                )
        );
    }

    @Test
    void validSaveCreatesOneLogMetricAndEvent() {
        service.saveData("k", "v");

        assertEquals(Optional.of("v"), storage.findDataByKey("k"));
        assertEquals(1, counting.saves);
        assertEquals(List.of("save key=k"), logs);
        assertEquals(List.of("save=10"), metrics);
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "k", Optional.of("v"))), events);
    }

    @Test
    void invalidCallIsRejectedBeforeDelegation() {
        assertThrows(IllegalArgumentException.class, () -> service.saveData(" ", "v"));

        assertEquals(0, counting.calls());
        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
    }

    @Test
    void deleteInvalidatesCacheAndPublishesEvent() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(0, counting.finds);

        assertTrue(service.deleteData("k"));

        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, counting.finds);
        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "k", Optional.of("v")),
                new DataEvent(DataOperation.DELETED, "k", Optional.empty())
        ), events);
    }

    private long tick() {
        now += 10;
        return now;
    }
}
