package com.timeserieswindowdataaggregation.configs;

import com.timeserieswindowdataaggregation.domain.models.Metric;
import com.timeserieswindowdataaggregation.domain.models.WindowType;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class ConfigLoader {

    public static WindowConfig load() {
        Properties properties = new Properties();
        try(InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("applications.properties")) {
            if (input == null) {
                return getDefaultWindowConfig();
            } else {
                properties.load(input);
                Set<Metric> metrics = getMetricsFromConfig(properties.getProperty("metrics"));
                return new WindowConfig(
                        Long.parseLong(properties.getProperty("windowSize")),
                        Long.parseLong(properties.getProperty("slideMillis")),
                        Long.parseLong(properties.getProperty("allowedDelay")),
                        metrics,
                        Double.parseDouble(properties.getProperty("alpha")),
                        Integer.parseInt(properties.getProperty("workers")),
                        WindowType.valueOf(properties.getProperty("windowType"))
                );
            }
        } catch (IOException e) {
            return getDefaultWindowConfig();
        }
    }

    private static WindowConfig getDefaultWindowConfig() {
        return new WindowConfig(
                5000,           // window size 5 seconds
                1000,           // slide 1 second → sliding window
                2000,           // allowed delay 2 seconds
                Set.of(Metric.COUNT, Metric.AVG, Metric.MAX),
                0.8,
                2,
                WindowType.SLIDING
        );
    }

    private static Set<Metric> getMetricsFromConfig(String metrics) {
        Set<Metric> metricSet = new HashSet<>();
        String[] tokens = metrics.split(",");

        for (String token : tokens) {
            metricSet.add(Metric.valueOf(token));
        }

        return metricSet;
    }
}
