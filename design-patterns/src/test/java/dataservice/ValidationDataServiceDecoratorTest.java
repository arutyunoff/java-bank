package dataservice;

import dataservice.core.InMemoryDataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationDataServiceDecoratorTest {
    private final CountingDataService delegate = new CountingDataService(new InMemoryDataService());
    private final ValidationDataServiceDecorator service = new ValidationDataServiceDecorator(delegate);

    @Test
    void nullIsRejectedWithoutDelegateCall() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "v"));
        assertThrows(NullPointerException.class, () -> service.saveData("k", null));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
        assertEquals(0, delegate.calls());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t\n"})
    void blankKeyIsRejectedWithoutDelegateCall(String key) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.findDataByKey(key));
        assertEquals("key must not be blank", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> service.saveData(key, "v"));
        assertThrows(IllegalArgumentException.class, () -> service.deleteData(key));
        assertEquals(0, delegate.calls());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t\n"})
    void blankDataIsRejectedWithoutDelegateCall(String data) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.saveData("k", data));
        assertEquals("data must not be blank", e.getMessage());
        assertEquals(0, delegate.calls());
    }

    @Test
    void dataOfMaxLengthIsSaved() {
        String data = "a".repeat(1000);

        service.saveData("k", data);

        assertEquals(1, delegate.saves);
        assertEquals(Optional.of(data), service.findDataByKey("k"));
    }

    @Test
    void tooLongDataIsRejectedWithoutDelegateCall() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.saveData("k", "a".repeat(1001)));
        assertEquals("data length must not exceed 1000", e.getMessage());
        assertEquals(0, delegate.calls());
    }
}
