package dev.playground.java;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public final class WalletTransferScenario implements ConcurrencyScenario {
    @Override
    public String id() {
        return "java-wallet-transfer-safety";
    }

    @Override
    public String title() {
        return "Java: safe wallet-to-wallet transfer";
    }

    @Override
    public String description() {
        return "Broken mode transfers without synchronization. Fixed mode locks wallets in stable order.";
    }

    @Override
    public ScenarioResult run(ScenarioMode mode, int workload) throws InterruptedException {
        int walletsCount = 10;
        int initialBalance = 1_000;
        List<Wallet> wallets = new ArrayList<>();
        for (int i = 0; i < walletsCount; i++) {
            wallets.add(new Wallet(i, initialBalance));
        }

        int initialTotal = walletsCount * initialBalance;
        int workers = Math.max(4, Runtime.getRuntime().availableProcessors());
        CountDownLatch startGate = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        long start = System.currentTimeMillis();

        for (int worker = 0; worker < workers; worker++) {
            final int seed = worker;
            Thread thread = new Thread(() -> runTransfers(wallets, workload, mode, seed, startGate));
            threads.add(thread);
            thread.start();
        }

        startGate.countDown();
        for (Thread thread : threads) {
            thread.join();
        }

        int finalTotal = wallets.stream().mapToInt(Wallet::balance).sum();
        long negatives = wallets.stream().filter(w -> w.balance() < 0).count();
        long elapsed = System.currentTimeMillis() - start;

        return new ScenarioResult(
                title(),
                mode.name(),
                elapsed,
                "initialTotal=" + initialTotal +
                        ", finalTotal=" + finalTotal +
                        ", negativeWallets=" + negatives
        );
    }

    private void runTransfers(List<Wallet> wallets, int workload, ScenarioMode mode, int seed, CountDownLatch startGate) {
        try {
            startGate.await();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
            return;
        }

        Random random = new Random(seed * 9973L + System.nanoTime());
        for (int i = 0; i < workload; i++) {
            Wallet from = wallets.get(random.nextInt(wallets.size()));
            Wallet to = wallets.get(random.nextInt(wallets.size()));
            if (from.id == to.id) {
                continue;
            }
            int amount = 1 + random.nextInt(7);
            if (mode == ScenarioMode.BROKEN) {
                unsafeTransfer(from, to, amount);
            } else {
                safeTransfer(from, to, amount);
            }
        }
    }

    private void unsafeTransfer(Wallet from, Wallet to, int amount) {
        if (from.balance >= amount) {
            from.balance -= amount;
            to.balance += amount;
        }
    }

    private void safeTransfer(Wallet from, Wallet to, int amount) {
        Wallet first = from.id < to.id ? from : to;
        Wallet second = from.id < to.id ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance >= amount) {
                    from.balance -= amount;
                    to.balance += amount;
                }
            }
        }
    }

    private static final class Wallet {
        private final int id;
        private int balance;

        private Wallet(int id, int balance) {
            this.id = id;
            this.balance = balance;
        }

        private int balance() {
            return balance;
        }
    }
}
