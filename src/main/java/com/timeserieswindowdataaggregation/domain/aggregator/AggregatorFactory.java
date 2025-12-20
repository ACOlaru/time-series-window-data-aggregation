package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.models.Metric;

public interface AggregatorFactory {
    Aggregator create(Metric metric);
}
