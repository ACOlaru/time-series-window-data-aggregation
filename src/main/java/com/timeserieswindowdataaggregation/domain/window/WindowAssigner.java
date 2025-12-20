package com.timeserieswindowdataaggregation.domain.window;

import java.util.List;

public interface WindowAssigner {
    List<Long> assignWindow(long eventTime);
}
