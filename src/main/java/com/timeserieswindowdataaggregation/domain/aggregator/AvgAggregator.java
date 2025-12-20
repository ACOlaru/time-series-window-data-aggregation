package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

public class AvgAggregator implements Aggregator {
    private double sum = 0;
    private long count = 0;

    @Override
    public void add(Event event) {
        sum += event.value();
        count++;
    }

    @Override
    public void remove(Event event) {
        sum -= event.value();
        count--;
    }

    @Override
    public MetricResult<?> getResult() {
        if (count == 0) {
            return new MetricResult<>(0, Metric.AVG);
        }

        return new MetricResult<>(sum / count, Metric.AVG);
    }
}
