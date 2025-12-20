package com.timeserieswindowdataaggregation;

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

        WindowConfig config = new WindowConfig(
                5000,           // window size 5 seconds
                1000,           // slide 1 second → sliding window
                2000,           // allowed delay 2 seconds
                Set.of(Metric.COUNT, Metric.AVG, Metric.MAX),
                0.8
        );

        EventProcessorImpl processor = new EventProcessorImpl(2, config);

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