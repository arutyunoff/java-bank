package dataservice;

import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CachingDataServiceDecoratorTest {
    private final InMemoryDataService storage = new InMemoryDataService();
    private final CountingDataService delegate = new CountingDataService(storage);

    @Test
    void secondFindOfSameKeyUsesCache() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());
        storage.saveData("k", "v1");

        assertEquals(Optional.of("v1"), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);

        storage.saveData("k", "v2");
        assertEquals(Optional.of("v1"), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);
    }

    @Test
    void presentResultsOnlyDoesNotCacheEmptyResult() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());

        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(2, delegate.finds);

        storage.saveData("k", "v");
        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(3, delegate.finds);
    }

    @Test
    void allResultsCachesEmptyResult() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.allResults());

        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);

        storage.saveData("k", "v");
        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);
    }

    @Test
    void saveUpdatesCachedValue() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());
        storage.saveData("k", "v1");
        service.findDataByKey("k");

        service.saveData("k", "v2");

        assertEquals(1, delegate.saves);
        assertEquals(Optional.of("v2"), storage.findDataByKey("k"));
        assertEquals(Optional.of("v2"), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);
    }

    @Test
    void deleteInvalidatesCachedValue() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());
        storage.saveData("k", "v");
        service.findDataByKey("k");

        assertTrue(service.deleteData("k"));

        assertEquals(Optional.empty(), service.findDataByKey("k"));
        assertEquals(2, delegate.finds);
    }

    @Test
    void failedSaveKeepsCache() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());
        storage.saveData("k", "v1");
        service.findDataByKey("k");
        delegate.fail = true;

        assertThrows(IllegalStateException.class, () -> service.saveData("k", "v2"));

        assertEquals(Optional.of("v1"), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);
    }

    @Test
    void failedDeleteKeepsCache() {
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(delegate,
                CachePolicies.presentResultsOnly());
        storage.saveData("k", "v");
        service.findDataByKey("k");
        delegate.fail = true;

        assertThrows(IllegalStateException.class, () -> service.deleteData("k"));

        assertEquals(Optional.of("v"), service.findDataByKey("k"));
        assertEquals(1, delegate.finds);
    }
}
