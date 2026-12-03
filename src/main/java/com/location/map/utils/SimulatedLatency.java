package com.location.map.utils;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Sleeps for {@code app.simulated-latency} so the difference between a cache miss and a hit is visible. */
@Component
public class SimulatedLatency {

    private final Duration delay;

    public SimulatedLatency(@Value("${app.simulated-latency:3s}") Duration delay) {
        this.delay = delay;
    }

    public void pause() {
        if (delay.isZero() || delay.isNegative()) {
            return;
        }
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
