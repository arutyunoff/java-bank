package dataservice;

import dataservice.core.InMemoryDataService;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservableDataServiceDecoratorTest {
    private final CountingDataService delegate = new CountingDataService(new InMemoryDataService());
    private final ObservableDataServiceDecorator service = new ObservableDataServiceDecorator(delegate);
    private final List<DataEvent> events = new ArrayList<>();
    private final DataServiceListener listener = events::add;

    @Test
    void addDuplicateAndRemoveListener() {
        assertTrue(service.addListener(listener));
        assertFalse(service.addListener(listener));

        service.saveData("k", "v1");
        assertEquals(1, events.size());

        assertTrue(service.removeListener(listener));
        assertFalse(service.removeListener(listener));

        service.saveData("k", "v2");
        assertEquals(1, events.size());
        assertEquals(2, delegate.saves);
    }

    @Test
    void nullListenerIsRejected() {
        assertThrows(NullPointerException.class, () -> service.addListener(null));
        assertThrows(NullPointerException.class, () -> service.removeListener(null));
    }

    @Test
    void saveCreatesSavedEventWithValue() {
        service.addListener(listener);

        service.saveData("k", "v");

        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "k", Optional.of("v"))), events);
        assertEquals(1, delegate.saves);
    }

    @Test
    void deleteCreatesDeletedEventWithEmptyValue() {
        service.addListener(listener);
        delegate.saveData("k", "v");

        assertTrue(service.deleteData("k"));

        assertEquals(List.of(new DataEvent(DataOperation.DELETED, "k", Optional.empty())), events);
        assertEquals(1, delegate.deletes);
    }

    @Test
    void findAndFailedDeleteCreateNoEvents() {
        service.addListener(listener);
        delegate.saveData("k", "v");

        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertFalse(service.deleteData("missing"));

        assertEquals(1, delegate.finds);
        assertEquals(1, delegate.deletes);
        assertTrue(events.isEmpty());
    }

    @Test
    void listenersAreNotifiedInRegistrationOrder() {
        List<String> res = new ArrayList<>();
        service.addListener(event -> res.add("first"));
        service.addListener(event -> res.add("second"));

        service.saveData("k", "v");

        assertEquals(List.of("first", "second"), res);
    }

    @Test
    void subscriptionChangeInsideCallbackAffectsOnlyNextEvent() {
        List<String> res = new ArrayList<>();
        DataServiceListener second = event -> res.add("second");
        DataServiceListener third = event -> res.add("third");
        service.addListener(event -> {
            res.add("first");
            service.removeListener(second);
            service.addListener(third);
        });
        service.addListener(second);

        service.saveData("k", "v1");
        assertEquals(List.of("first", "second"), res);

        res.clear();
        service.saveData("k", "v2");
        assertEquals(List.of("first", "third"), res);
    }
}
