package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public final class ValidationDataServiceDecorator extends DataServiceDecorator {
    private static final int MAX_LENGTH = 1000;

    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        checkKey(key);
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        checkKey(key);
        checkData(data);
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        checkKey(key);
        return delegate.deleteData(key);
    }

    private static void checkKey(String key) {
        Objects.requireNonNull(key, "key is null");
        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }

    private static void checkData(String data) {
        Objects.requireNonNull(data, "data is null");
        if (data.isBlank()) {
            throw new IllegalArgumentException("data must not be blank");
        }
        if (data.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("data length must not exceed " + MAX_LENGTH);
        }
    }
}
