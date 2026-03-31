package dev.playground.kotlin

enum class KtScenarioMode { BROKEN, FIXED }

data class KtScenarioResult(
    val name: String,
    val mode: String,
    val elapsedMs: Long,
    val details: String,
)

interface KtScenario {
    val id: String
    val title: String
    val description: String
    suspend fun run(mode: KtScenarioMode, workload: Int): KtScenarioResult
}
