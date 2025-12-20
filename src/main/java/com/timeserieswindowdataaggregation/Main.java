package com.timeserieswindowdataaggregation;

import com.timeserieswindowdataaggregation.configs.ConfigLoader;
import com.timeserieswindowdataaggregation.configs.WindowConfig;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.window.WindowResult;
import com.timeserieswindowdataaggregation.processor.EventProcessorImpl;

import java.util.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        WindowConfig config = ConfigLoader.load();

        EventProcessorImpl processor = new EventProcessorImpl(config);

        long startTime = System.currentTimeMillis();

        Set<String> keys = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            String key = "key" + (i % 5);
            keys.add(key);
            Event e = new Event(
                    UUID.randomUUID().toString(),
                    Math.random() * 100,
                    key,
                    startTime + i * 150,
                    System.currentTimeMillis()
            );
            processor.process(e);
            Thread.sleep(100);
        }

        Event lateEvent = new Event(
                UUID.randomUUID().toString(),
                999.0,
                "key0",
                startTime - 5000,
                System.currentTimeMillis()
        );
        processor.process(lateEvent);

        Event tooLate = new Event("late1", 123.0, "key0", startTime - 10000, System.currentTimeMillis());
        processor.process(tooLate);

        Event onTime = new Event("ontime", 77.0, "key0", startTime + 500, System.currentTimeMillis());
        processor.process(onTime);
        Thread.sleep(2000);

        for (String key : keys) {
            List<WindowResult> results = processor.getResults(key);
            System.out.println("Results for " + key + ":");
            for (WindowResult window : results) {
                System.out.println(window);
            }
        }

        processor.shutdown();
    }
}