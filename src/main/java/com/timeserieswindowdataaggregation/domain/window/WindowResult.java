package com.timeserieswindowdataaggregation.domain.window;


import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;

import java.util.List;

public record WindowResult(
        String key,
        long startTime,
        long endTime,
        List<MetricResult<?>> results
){
}
