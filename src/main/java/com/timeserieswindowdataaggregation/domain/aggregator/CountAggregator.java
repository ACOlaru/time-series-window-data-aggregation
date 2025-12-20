package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

public class CountAggregator implements Aggregator {
    private int count = 0;

    @Override
    public void add(Event event) {
        count++;
    }

    @Override
    public void remove(Event event) {
        count--;
    }

    @Override
    public MetricResult<?> getResult() {
        return new MetricResult<>(count, Metric.COUNT);
    }
}
