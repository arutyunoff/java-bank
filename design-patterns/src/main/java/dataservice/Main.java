package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.ObservableDataServiceDecorator;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;

public class Main {
    public static void main(String[] args) {
        LogSink logSink = System.out::println;
        MetricSink metricSink = (operation, elapsedNanos) ->
                System.out.println(operation + " took " + elapsedNanos + " ns");

        DataService storage = new InMemoryDataService();

        DataService cached = new CachingDataServiceDecorator(
                storage,
                CachePolicies.presentResultsOnly()
        );

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(System.out::println);

        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                System::nanoTime,
                                metricSink
                        ),
                        logSink
                )
        );

        service.saveData("user", "Alice");
        service.findDataByKey("user");
        service.deleteData("user");
    }
}
