package com.timeserieswindowdataaggregation.processor;

import com.timeserieswindowdataaggregation.configs.WindowConfig;
import com.timeserieswindowdataaggregation.domain.aggregator.AggregatorFactoryImpl;
import com.timeserieswindowdataaggregation.domain.models.Event;
import com.timeserieswindowdataaggregation.domain.window.KeyState;
import com.timeserieswindowdataaggregation.domain.window.WindowResult;

import java.util.List;
import java.util.concurrent.*;

public class EventProcessorImpl implements EventProcessor{
    private final ExecutorService[] executors;
    private final ConcurrentHashMap<String, KeyState> maps = new ConcurrentHashMap<>();
    private final WindowConfig windowConfig;

    public EventProcessorImpl(WindowConfig windowConfig) {
        this.executors = new ExecutorService[windowConfig.workers()];
        this.windowConfig = windowConfig;

        for (int i = 0; i < windowConfig.workers(); i++) {
            executors[i] = Executors.newSingleThreadExecutor();
        }
    }

    @Override
    public void process(Event event) {
        int index = executorIndex(event.key());
        executors[index].submit(() -> handleEvent(event));
    }

    private int executorIndex(String key) {
        return (key.hashCode() & Integer.MAX_VALUE) % executors.length;
    }

    private void handleEvent(Event event) {
        KeyState keyState = maps.computeIfAbsent(event.key(), k -> createKeyState(k));

        keyState.acceptEvent(event);
        keyState.removeExpiredWindows();
    }

    private KeyState createKeyState(String k) {
        return new KeyState(k, windowConfig, new AggregatorFactoryImpl(windowConfig.alpha()));
    }

    @Override
    public List<WindowResult> getResults(String key) {
        int index = executorIndex(key);

        Future<List<WindowResult>> future = executors[index].submit( () -> {
                KeyState keyState = maps.get(key);
                return keyState == null ? List.of() : keyState.getSnapshot();
            }
        );

        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while fetching results", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to fetch results", e);
        }
    }

    public void shutdown() {
        for (ExecutorService executor : executors) {
            executor.shutdown();
        }
    }
}
