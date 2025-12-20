package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

import java.util.TreeMap;

public class MinAggregator implements Aggregator {
    private final TreeMap<Double, Integer> totalCount = new TreeMap<>();

    @Override
    public void add(Event event) {
        totalCount.computeIfAbsent(event.value(), k -> 0);
        totalCount.put(event.value(), totalCount.get(event.value()) + 1);
    }

    @Override
    public void remove(Event event) {
        totalCount.computeIfPresent(event.value(), (k, v) -> v == 0 ? null : v - 1);
    }

    @Override
    public MetricResult<?> getResult() {
        if (totalCount.isEmpty()) return new MetricResult<>(0, Metric.MIN);
        return new MetricResult<>(totalCount.firstKey(), Metric.MIN);
    }
}
