package dev.playground.java;

public interface ConcurrencyScenario {
    String id();

    String title();

    String description();

    ScenarioResult run(ScenarioMode mode, int workload) throws InterruptedException;
}
