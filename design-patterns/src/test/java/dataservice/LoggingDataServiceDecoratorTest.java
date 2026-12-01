package dataservice;

import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggingDataServiceDecoratorTest {
    private final CountingDataService delegate = new CountingDataService(new InMemoryDataService());
    private final List<String> logs = new ArrayList<>();
    private final LoggingDataServiceDecorator service = new LoggingDataServiceDecorator(delegate, logs::add);

    @Test
    void logsExactMessageForEachOperation() {
        service.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(Optional.empty(), service.findDataByKey("x"));
        assertTrue(service.deleteData("k"));
        assertFalse(service.deleteData("k"));

        assertEquals(List.of(
                "save key=k",
                "find key=k found=true",
                "find key=x found=false",
                "delete key=k deleted=true",
                "delete key=k deleted=false"
        ), logs);
        assertEquals(5, delegate.calls());
    }

    @Test
    void noLogWhenDelegateFails() {
        delegate.fail = true;

        IllegalStateException e1 = assertThrows(IllegalStateException.class, () -> service.findDataByKey("k"));
        IllegalStateException e2 = assertThrows(IllegalStateException.class, () -> service.saveData("k", "v"));
        IllegalStateException e3 = assertThrows(IllegalStateException.class, () -> service.deleteData("k"));

        assertSame(delegate.error, e1);
        assertSame(delegate.error, e2);
        assertSame(delegate.error, e3);
        assertEquals(3, delegate.calls());
        assertTrue(logs.isEmpty());
    }
}
