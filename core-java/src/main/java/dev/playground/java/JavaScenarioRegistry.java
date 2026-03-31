package dev.playground.java;

import java.util.List;

public final class JavaScenarioRegistry {
    private JavaScenarioRegistry() {
    }

    public static List<ConcurrencyScenario> all() {
        return List.of(
                new RaceConditionScenario(),
                new DeadlockScenario(),
                new WalletTransferScenario(),
                new ShipmentSynchronizationScenario()
        );
    }
}
