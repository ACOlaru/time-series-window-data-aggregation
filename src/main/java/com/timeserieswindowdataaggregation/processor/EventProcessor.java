package com.timeserieswindowdataaggregation.processor;

import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.window.WindowResult;

import java.util.List;

public interface EventProcessor {
    void process(Event event);
    List<WindowResult> getResults(String key);
}
