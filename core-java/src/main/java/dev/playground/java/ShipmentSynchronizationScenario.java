package dev.playground.java;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public final class ShipmentSynchronizationScenario implements ConcurrencyScenario {
    @Override
    public String id() {
        return "java-payment-shipment-sync";
    }

    @Override
    public String title() {
        return "Java: payment/warehouse entity synchronization";
    }

    @Override
    public String description() {
        return "Broken mode ships before payment confirmation. Fixed mode waits for payment latch per order.";
    }

    @Override
    public ScenarioResult run(ScenarioMode mode, int workload) throws InterruptedException {
        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < workload; i++) {
            orders.add(new Order());
        }

        long start = System.currentTimeMillis();
        List<Thread> paymentThreads = new ArrayList<>();
        List<Thread> shippingThreads = new ArrayList<>();

        for (Order order : orders) {
            Thread pay = new Thread(() -> processPayment(order, mode));
            Thread ship = new Thread(() -> processShipment(order, mode));
            paymentThreads.add(pay);
            shippingThreads.add(ship);
            pay.start();
            ship.start();
        }

        for (Thread t : paymentThreads) t.join();
        for (Thread t : shippingThreads) t.join();

        long shippedWithoutPayment = orders.stream().filter(o -> o.shipped && !o.paid).count();
        long shipped = orders.stream().filter(o -> o.shipped).count();
        long elapsed = System.currentTimeMillis() - start;

        return new ScenarioResult(
                title(),
                mode.name(),
                elapsed,
                "orders=" + workload + ", shipped=" + shipped + ", shippedWithoutPayment=" + shippedWithoutPayment
        );
    }

    private void processPayment(Order order, ScenarioMode mode) {
        try {
            Thread.sleep(2);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        order.paid = true;
        if (mode == ScenarioMode.FIXED) {
            order.paymentDone.countDown();
        }
    }

    private void processShipment(Order order, ScenarioMode mode) {
        if (mode == ScenarioMode.FIXED) {
            try {
                order.paymentDone.await();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        order.shipped = true;
    }

    private static final class Order {
        private volatile boolean paid;
        private volatile boolean shipped;
        private final CountDownLatch paymentDone = new CountDownLatch(1);
    }
}
