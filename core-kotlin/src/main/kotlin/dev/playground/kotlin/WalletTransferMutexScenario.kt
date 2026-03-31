package dev.playground.kotlin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random
import kotlin.system.measureTimeMillis

class WalletTransferMutexScenario : KtScenario {
    override val id: String = "kotlin-wallet-transfer-mutex"
    override val title: String = "Kotlin: wallet transfer safety with Mutex"
    override val description: String = "Broken mode updates balances without mutex. Fixed mode locks two wallets in stable order."

    override suspend fun run(mode: KtScenarioMode, workload: Int): KtScenarioResult {
        val wallets = List(10) { Wallet(id = it, balance = 1_000) }
        val initialTotal = wallets.sumOf { it.balance }

        val elapsed = measureTimeMillis {
            withContext(Dispatchers.Default) {
                coroutineScope {
                    val workers = List(8) { workerId ->
                        async {
                            val random = Random(workerId * 73 + workload)
                            repeat(workload) {
                                val from = wallets[random.nextInt(wallets.size)]
                                val to = wallets[random.nextInt(wallets.size)]
                                if (from.id != to.id) {
                                    val amount = random.nextInt(1, 8)
                                    if (mode == KtScenarioMode.BROKEN) unsafeTransfer(from, to, amount)
                                    else safeTransfer(from, to, amount)
                                }
                            }
                        }
                    }
                    workers.awaitAll()
                }
            }
        }

        val finalTotal = wallets.sumOf { it.balance }
        val negatives = wallets.count { it.balance < 0 }

        return KtScenarioResult(
            name = title,
            mode = mode.name,
            elapsedMs = elapsed,
            details = "initialTotal=$initialTotal, finalTotal=$finalTotal, negativeWallets=$negatives"
        )
    }

    private fun unsafeTransfer(from: Wallet, to: Wallet, amount: Int) {
        if (from.balance >= amount) {
            from.balance -= amount
            to.balance += amount
        }
    }

    private suspend fun safeTransfer(from: Wallet, to: Wallet, amount: Int) {
        val first = if (from.id < to.id) from else to
        val second = if (from.id < to.id) to else from
        first.mutex.withLock {
            second.mutex.withLock {
                if (from.balance >= amount) {
                    from.balance -= amount
                    to.balance += amount
                }
            }
        }
    }

    private data class Wallet(
        val id: Int,
        var balance: Int,
        val mutex: Mutex = Mutex(),
    )
}
