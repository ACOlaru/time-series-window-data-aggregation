package com.timeserieswindowdataaggregation.domain.models;

public record Event(
        String id,
        double value,
        String key,
        long eventTime,
        long ingestionTime
) {}
