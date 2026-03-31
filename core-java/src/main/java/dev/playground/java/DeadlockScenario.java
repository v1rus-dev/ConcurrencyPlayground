package dev.playground.java;

public final class DeadlockScenario implements ConcurrencyScenario {
    private final Object left = new Object();
    private final Object right = new Object();

    @Override
    public String id() {
        return "java-deadlock-lock-order";
    }

    @Override
    public String title() {
        return "Java: deadlock by inconsistent lock order";
    }

    @Override
    public String description() {
        return "Broken mode acquires locks in opposite order. Fixed mode enforces single order.";
    }

    @Override
    public ScenarioResult run(ScenarioMode mode, int workload) throws InterruptedException {
        long start = System.currentTimeMillis();
        if (mode == ScenarioMode.BROKEN) {
            Thread t1 = new Thread(() -> lockInOrder(left, right, workload));
            Thread t2 = new Thread(() -> lockInOrder(right, left, workload));
            t1.start();
            t2.start();
            t1.join(350);
            t2.join(350);
            boolean deadlocked = t1.isAlive() || t2.isAlive();
            if (deadlocked) {
                t1.interrupt();
                t2.interrupt();
            }
            long elapsed = System.currentTimeMillis() - start;
            return new ScenarioResult(title(), mode.name(), elapsed,
                    deadlocked ? "deadlock reproduced" : "no deadlock this run");
        }

        Thread t1 = new Thread(() -> lockInOrder(left, right, workload));
        Thread t2 = new Thread(() -> lockInOrder(left, right, workload));
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        long elapsed = System.currentTimeMillis() - start;
        return new ScenarioResult(title(), mode.name(), elapsed, "completed without deadlock");
    }

    private void lockInOrder(Object a, Object b, int workload) {
        for (int i = 0; i < workload; i++) {
            synchronized (a) {
                synchronized (b) {
                    // no-op
                }
            }
        }
    }
}
