package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;

public interface Aggregator {
    void add(Event event);
    void remove(Event event);
    MetricResult<?> getResult();
}
