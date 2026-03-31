package dev.playground.ui

import dev.playground.java.JavaScenarioRegistry
import dev.playground.java.ScenarioMode
import dev.playground.kotlin.KtScenarioMode
import dev.playground.kotlin.kotlinScenarios
import kotlinx.coroutines.runBlocking
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.SwingUtilities

private data class ScenarioItem(val label: String, val runBroken: () -> String, val runFixed: () -> String) {
    override fun toString(): String = label
}

fun main() {
    SwingUtilities.invokeLater { createUi() }
}

private fun createUi() {
    val frame = JFrame("Concurrency Playground")
    val output = JTextArea().apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
    }

    val javaItems = JavaScenarioRegistry.all().map { scenario ->
        val workload = javaWorkload(scenario.id())
        ScenarioItem(
            label = scenario.title(),
            runBroken = {
                val result = scenario.run(ScenarioMode.BROKEN, workload)
                "[JAVA][BROKEN] ${result.name()} | ${result.details()} | ${result.elapsedMs()}ms | workload=$workload"
            },
            runFixed = {
                val result = scenario.run(ScenarioMode.FIXED, workload)
                "[JAVA][FIXED] ${result.name()} | ${result.details()} | ${result.elapsedMs()}ms | workload=$workload"
            }
        )
    }

    val kotlinItems = kotlinScenarios().map { scenario ->
        val workload = kotlinWorkload(scenario.id)
        ScenarioItem(
            label = scenario.title,
            runBroken = {
                val result = runBlocking { scenario.run(KtScenarioMode.BROKEN, workload) }
                "[KOTLIN][BROKEN] ${result.name} | ${result.details} | ${result.elapsedMs}ms | workload=$workload"
            },
            runFixed = {
                val result = runBlocking { scenario.run(KtScenarioMode.FIXED, workload) }
                "[KOTLIN][FIXED] ${result.name} | ${result.details} | ${result.elapsedMs}ms | workload=$workload"
            }
        )
    }

    val model = (javaItems + kotlinItems).toTypedArray()
    val scenarioSelect = JComboBox(model)
    scenarioSelect.preferredSize = Dimension(620, 30)

    val runBroken = JButton("Run Broken")
    val runFixed = JButton("Run Fixed")

    runBroken.addActionListener {
        val selected = scenarioSelect.selectedItem as ScenarioItem
        output.append(selected.runBroken() + "\n")
    }

    runFixed.addActionListener {
        val selected = scenarioSelect.selectedItem as ScenarioItem
        output.append(selected.runFixed() + "\n")
    }

    val controls = JPanel().apply {
        add(JLabel("Scenario:"))
        add(scenarioSelect)
        add(runBroken)
        add(runFixed)
    }

    frame.layout = BorderLayout()
    frame.add(controls, BorderLayout.NORTH)
    frame.add(JScrollPane(output), BorderLayout.CENTER)
    frame.minimumSize = Dimension(980, 480)
    frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
    frame.isVisible = true
}

private fun javaWorkload(id: String): Int = when (id) {
    "java-payment-shipment-sync" -> 500
    "java-deadlock-lock-order" -> 2_000
    "java-wallet-transfer-safety" -> 20_000
    else -> 100_000
}

private fun kotlinWorkload(id: String): Int = when (id) {
    "kotlin-coroutine-cancellation" -> 5_000_000
    "kotlin-wallet-transfer-mutex" -> 100_000
    else -> 100_000
}
