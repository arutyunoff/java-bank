package dataservice.core;

import dataservice.api.DataService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryDataService implements DataService {
    private final Map<String, String> map = new HashMap<>();

    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key, "key is null");
        return Optional.ofNullable(map.get(key));
    }

    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key, "key is null");
        Objects.requireNonNull(data, "data is null");
        map.put(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key, "key is null");
        return map.remove(key) != null;
    }
}
