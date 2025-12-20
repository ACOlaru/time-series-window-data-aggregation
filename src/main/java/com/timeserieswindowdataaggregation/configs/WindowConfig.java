package com.timeserieswindowdataaggregation.configs;

import com.timeserieswindowdataaggregation.domain.models.Metric;
import com.timeserieswindowdataaggregation.domain.models.WindowType;

import java.util.Set;

// Sliding window => window size != slide time
// Tumbling window => window size == slide time
public record WindowConfig(
        long windowSizeMillis,
        long slideMillis,
        long allowedDelayMillis,
        Set<Metric> metrics,
        double alpha,
        int workers,
        WindowType windowType
) {}
