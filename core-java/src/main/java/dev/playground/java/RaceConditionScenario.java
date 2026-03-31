package dev.playground.java;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class RaceConditionScenario implements ConcurrencyScenario {
    @Override
    public String id() {
        return "java-race-counter";
    }

    @Override
    public String title() {
        return "Java: race condition on counter++";
    }

    @Override
    public String description() {
        return "Broken mode uses plain int increment from many threads; fixed mode uses AtomicInteger.";
    }

    @Override
    public ScenarioResult run(ScenarioMode mode, int workload) throws InterruptedException {
        long start = System.currentTimeMillis();
        int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
        int expected = threads * workload;
        List<Thread> pool = new ArrayList<>();

        if (mode == ScenarioMode.BROKEN) {
            final int[] counter = new int[]{0};
            for (int t = 0; t < threads; t++) {
                pool.add(new Thread(() -> {
                    for (int i = 0; i < workload; i++) {
                        counter[0]++;
                    }
                }));
            }
            for (Thread thread : pool) thread.start();
            for (Thread thread : pool) thread.join();
            long elapsed = System.currentTimeMillis() - start;
            return new ScenarioResult(title(), mode.name(), elapsed,
                    "expected=" + expected + ", actual=" + counter[0]);
        }

        AtomicInteger counter = new AtomicInteger();
        for (int t = 0; t < threads; t++) {
            pool.add(new Thread(() -> {
                for (int i = 0; i < workload; i++) {
                    counter.incrementAndGet();
                }
            }));
        }
        for (Thread thread : pool) thread.start();
        for (Thread thread : pool) thread.join();
        long elapsed = System.currentTimeMillis() - start;
        return new ScenarioResult(title(), mode.name(), elapsed,
                "expected=" + expected + ", actual=" + counter.get());
    }
}
