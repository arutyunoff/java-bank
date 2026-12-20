package dataservice;

import dataservice.api.DataService;

import java.util.Optional;

class CountingDataService implements DataService {
    final IllegalStateException error = new IllegalStateException("delegate failed");

    private final DataService delegate;
    int finds;
    int saves;
    int deletes;
    boolean fail;

    CountingDataService(DataService delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        finds++;
        checkFail();
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        saves++;
        checkFail();
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        deletes++;
        checkFail();
        return delegate.deleteData(key);
    }

    int calls() {
        return finds + saves + deletes;
    }

    private void checkFail() {
        if (fail) {
            throw error;
        }
    }
}
