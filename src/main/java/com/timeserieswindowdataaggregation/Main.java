package com.timeserieswindowdataaggregation;

import com.timeserieswindowdataaggregation.configs.ConfigLoader;
import com.timeserieswindowdataaggregation.configs.WindowConfig;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;
import com.timeserieswindowdataaggregation.domain.window.WindowResult;
import com.timeserieswindowdataaggregation.processor.EventProcessorImpl;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        WindowConfig config = ConfigLoader.load();

        EventProcessorImpl processor = new EventProcessorImpl(config);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 10; i++) {
            String key = "key" + (i % 2);
            Event e = new Event(
                    UUID.randomUUID().toString(),
                    Math.random() * 100,
                    key,
                    startTime + i * 500,
                    System.currentTimeMillis()
            );
            processor.process(e);
            Thread.sleep(100);
        }

        Thread.sleep(2000);

        for (String key : List.of("key0", "key1")) {
            List<WindowResult> results = processor.getResults(key);
            System.out.println("Results for " + key + ":");
            for (WindowResult window : results) {
                System.out.println(window);
            }
        }

        processor.shutdown();
    }
}