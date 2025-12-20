package com.timeserieswindowdataaggregation.domain.window;

import com.timeserieswindowdataaggregation.configs.WindowConfig;

import java.util.ArrayList;
import java.util.List;

public class SlidingWindowAssigner implements WindowAssigner {
    private final WindowConfig windowConfig;

    public SlidingWindowAssigner(WindowConfig windowConfig) {
        this.windowConfig = windowConfig;
    }

    @Override
    public List<Long> assignWindow(long eventTime) {
      List<Long> startTimes = new ArrayList<>();

      long lastStart = (eventTime / windowConfig.slideMillis()) * windowConfig.slideMillis();

      for (long start = lastStart; start > eventTime - windowConfig.windowSizeMillis(); start -= windowConfig.windowSizeMillis()) {
          startTimes.add(start);
      }

      return startTimes;
    }
}
