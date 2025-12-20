package com.timeserieswindowdataaggregation.domain.metrics;

import com.timeserieswindowdataaggregation.domain.models.Metric;

public record MetricResult<T>(
        T value,
        Metric metric
) {
}
