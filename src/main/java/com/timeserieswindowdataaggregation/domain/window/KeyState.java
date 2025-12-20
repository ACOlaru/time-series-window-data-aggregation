package com.timeserieswindowdataaggregation.domain.window;

import com.timeserieswindowdataaggregation.configs.WindowConfig;
import com.timeserieswindowdataaggregation.domain.aggregator.*;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;
import com.timeserieswindowdataaggregation.domain.models.WindowType;

import java.util.*;

public class KeyState {
    private final String key;
    private final TreeMap<Long, WindowState> windows;
    private final WindowConfig windowConfig;
    private final AggregatorFactory aggregatorFactory;
    private long maxEventTimeSeen;
    private final WindowAssigner windowAssigner;

    public KeyState(String key, WindowConfig windowConfig, AggregatorFactory aggregatorFactory) {
        this.key = key;
        this.windows = new TreeMap<>();
        this.windowConfig = windowConfig;
        this.maxEventTimeSeen = 0;
        this.windowAssigner = (windowConfig.windowType() == WindowType.SLIDING) ?
                new SlidingWindowAssigner(windowConfig) :
                new TumblingWindowAssigner(windowConfig);
        this.aggregatorFactory = aggregatorFactory;
    }

    public void acceptEvent(Event event) {
        long t = event.eventTime();

        // Log dropped events later
        if (t < maxEventTimeSeen - windowConfig.allowedDelayMillis()) return;

        List<Long> startTimes = windowAssigner.assignWindow(t);

        maxEventTimeSeen = Math.max(maxEventTimeSeen, t);
        for (Long startTime : startTimes) {
            WindowState window = windows.computeIfAbsent(startTime, st -> createWindow(startTime));

            window.acceptEvent(event);
        }

        removeExpiredWindows();
    }

    private WindowState createWindow(long startTime) {
        Map<Metric, Aggregator> aggregators = createAggregatorsForWindow();
        long endTime = startTime + windowConfig.windowSizeMillis();
        return new WindowState(aggregators, key, startTime, endTime, windowConfig.allowedDelayMillis());
    }

    private Map<Metric, Aggregator> createAggregatorsForWindow() {
        Map<Metric, Aggregator> aggregators = new HashMap<>();
        for (Metric metric : windowConfig.metrics()) {
            aggregators.put(metric, aggregatorFactory.create(metric));
        }

        return aggregators;
    }

    public void removeExpiredWindows() {
        Iterator<Map.Entry<Long, WindowState>> iterator = windows.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Long, WindowState> entry = iterator.next();
            WindowState window = entry.getValue();

            if (window.getEndTime() + window.getAllowedDelay() < maxEventTimeSeen) {
                iterator.remove();
            }
        }
    }

    public List<WindowResult> getSnapshot() {
        List<WindowResult> windowResults = new ArrayList<>();

        for(WindowState windowState : windows.values()) {
            windowResults.add(windowState.getSnapshot());
        }

        return windowResults;
    }
}
