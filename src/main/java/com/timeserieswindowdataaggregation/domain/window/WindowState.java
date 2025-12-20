package com.timeserieswindowdataaggregation.domain.window;

import com.timeserieswindowdataaggregation.domain.aggregator.Aggregator;
import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Deque;
import java.util.Map;
import java.util.stream.Collectors;

public class WindowState {
    private final String key;
    private final long startTime;
    private final long endTime;
    private final long allowedDelay;
    private final Map<Metric, Aggregator> window;
    private final Deque<Event> events = new ArrayDeque<>();

    public WindowState(Map<Metric, Aggregator> window, String key, long startTime, long endTime, long allowedDelay) {
        this.key = key;
        this.startTime = startTime;
        this.endTime = endTime;
        this.allowedDelay = allowedDelay;
        this.window = window;
    }

    public void acceptEvent(Event event) {
        if (event.eventTime() < startTime || event.eventTime() > endTime + allowedDelay) {
            return;
        }

        events.add(event);
        for (Aggregator aggregator : window.values()) {
            aggregator.add(event);
        }
    }

    public void evictEvent() {
        while (!events.isEmpty() && events.peek().eventTime() < startTime) {
            Event event = events.pop();
            for (Aggregator aggregator : window.values()) {
                aggregator.remove(event);
            }
        }
    }

    public WindowResult getSnapshot() {
        evictEvent();

        List<MetricResult<?>> results = window.values()
                .stream()
                .<MetricResult<?>>map(Aggregator::getResult)
                .collect(Collectors.toList());

        return new WindowResult(
                key,
                startTime,
                endTime,
                results
        );
    }

    public long getEndTime() {
        return endTime;
    }

    public long getAllowedDelay() {
        return allowedDelay;
    }
}
