package dev.playground.kotlin

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger
import kotlin.system.measureTimeMillis

class CoroutineCancellationScenario : KtScenario {
    override val id: String = "kotlin-coroutine-cancellation"
    override val title: String = "Kotlin: cooperative cancellation"
    override val description: String = "Broken mode ignores cancellation in busy loop; fixed mode checks ensureActive()."

    override suspend fun run(mode: KtScenarioMode, workload: Int): KtScenarioResult {
        val counter = AtomicInteger(0)
        val elapsed = measureTimeMillis {
            withContext(Dispatchers.Default) {
                val job = launch {
                    repeat(workload) {
                        if (mode == KtScenarioMode.FIXED) {
                            ensureActive()
                        }
                        counter.incrementAndGet()
                    }
                }
                delay(5)
                job.cancel()
                job.join()
            }
        }
        return KtScenarioResult(
            name = title,
            mode = mode.name,
            elapsedMs = elapsed,
            details = if (mode == KtScenarioMode.BROKEN)
                "counter usually keeps growing close to workload: ${counter.get()}"
            else
                "counter stops earlier thanks to cooperative cancellation: ${counter.get()}"
        )
    }
}

fun kotlinScenarios(): List<KtScenario> = listOf(
    CoroutineCancellationScenario(),
    WalletTransferMutexScenario(),
)
