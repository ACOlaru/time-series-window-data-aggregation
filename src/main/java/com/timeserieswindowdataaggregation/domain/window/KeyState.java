package com.timeserieswindowdataaggregation.domain.window;

import com.timeserieswindowdataaggregation.configs.WindowConfig;
import com.timeserieswindowdataaggregation.domain.aggregator.*;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

import java.util.*;

public class KeyState {
    private final String key;
    private final TreeMap<Long, WindowState> windows;
    private final WindowConfig windowConfig;

    public KeyState(String key, WindowConfig windowConfig) {
        this.key = key;
        this.windows = new TreeMap<>();
        this.windowConfig = windowConfig;
    }

    public void acceptEvent(Event event) {
        long t = event.eventTime();

        if (t < System.currentTimeMillis() - windowConfig.allowedDelayMillis()) return;

        List<Long> startTimes = computeWindowStartTimes(t);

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
            switch (metric) {
                case COUNT -> aggregators.put(Metric.COUNT, new CountAggregator());
                case SUM   -> aggregators.put(Metric.SUM, new SumAggregator());
                case AVG   -> aggregators.put(Metric.AVG, new AvgAggregator());
                case MIN   -> aggregators.put(Metric.MIN, new MinAggregator());
                case MAX   -> aggregators.put(Metric.MAX, new MaxAggregator());
                case EWMA -> aggregators.put(Metric.EWMA, new EwmaAggregator(windowConfig.alpha()));
            }
        }

        return aggregators;
    }

    private List<Long> computeWindowStartTimes(long eventTime) {
       List<Long> startTimes = new ArrayList<>();

       long firstWindowStartTime = eventTime - windowConfig.windowSizeMillis() + windowConfig.slideMillis();
       firstWindowStartTime = Math.max(firstWindowStartTime, 0);

       for (long i = firstWindowStartTime; i <= eventTime; i += windowConfig.slideMillis()) {
           startTimes.add(i);
       }

       return startTimes;
    }

    public void removeExpiredWindows() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<Long, WindowState>> iterator = windows.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Long, WindowState> entry = iterator.next();
            WindowState window = entry.getValue();

            if (window.getEndTime() + window.getAllowedDelay() < now) {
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
