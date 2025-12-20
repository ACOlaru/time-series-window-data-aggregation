package com.timeserieswindowdataaggregation.domain.aggregator;

import com.timeserieswindowdataaggregation.domain.models.Metric;

public class AggregatorFactoryImpl implements AggregatorFactory {
    private final double alpha;

    public AggregatorFactoryImpl(double alpha) {
        this.alpha = alpha;
    }

    @Override
    public Aggregator create(Metric metric) {
        return switch (metric) {
            case COUNT -> new CountAggregator();
            case SUM   -> new SumAggregator();
            case AVG   -> new AvgAggregator();
            case MIN   -> new MinAggregator();
            case MAX   -> new MaxAggregator();
            case EWMA  -> new EwmaAggregator(alpha);
        };
    }
}
