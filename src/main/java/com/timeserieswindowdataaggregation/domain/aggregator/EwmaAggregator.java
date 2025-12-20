package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.metrics.MetricResult;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.models.Metric;

public class EwmaAggregator implements Aggregator {
    private final double alpha;
    private double ewma = Double.NaN;

    public EwmaAggregator(double alpha) {
        this.alpha = alpha;
    }

    @Override
    public void add(Event event) {
        double value = event.value();
        if (Double.isNaN(ewma)) {
            ewma = value; // initialize
        } else {
            ewma = alpha * value + (1 - alpha) * ewma;
        }
    }

    @Override
    public void remove(Event event) {
    }

    @Override
    public MetricResult<?> getResult() {
        return new MetricResult<>(Double.isNaN(ewma) ? 0.0 : ewma, Metric.EWMA);
    }
}
