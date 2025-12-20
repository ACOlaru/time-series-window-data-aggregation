package com.timeserieswindowdataaggregation.domain.window;

import com.timeserieswindowdataaggregation.configs.WindowConfig;

import java.util.ArrayList;
import java.util.List;

public class TumblingWindowAssigner implements WindowAssigner {
    private final WindowConfig windowConfig;

    public TumblingWindowAssigner(WindowConfig windowConfig) {
        this.windowConfig = windowConfig;
    }

    @Override
    public List<Long> assignWindow(long eventTime) {
        long windowStartTime = (eventTime / windowConfig.windowSizeMillis()) * windowConfig.windowSizeMillis();
        return List.of(windowStartTime);
    }
}
