package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

public class SumAggregator implements Aggregator {
    private double sum = 0;

    @Override
    public void add(Event event) {
        sum += event.value();
    }

    @Override
    public void remove(Event event) {
        sum -= event.value();
    }

    @Override
    public MetricResult<?> getResult() {
        return new MetricResult<>(sum, Metric.AVG);
    }
}
