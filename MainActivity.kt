package com.example.handingerrors

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.system.measureTimeMillis

class MainActivity : ComponentActivity() {

    // --- Log Levels ---
    enum class LogLevel { INFO, WARN, ERROR, DEBUG }

    // --- Custom Logger ---
    private fun log(level: LogLevel, message: String) {
        val formatted = "[${level.name}] $message"
        when (level) {
            LogLevel.INFO -> Log.i("DebugApp", formatted)
            LogLevel.WARN -> Log.w("DebugApp", formatted)
            LogLevel.ERROR -> Log.e("DebugApp", formatted)
            LogLevel.DEBUG -> Log.d("DebugApp", formatted)
        }
    }

    // --- Safe Error Simulation ---
    private fun simulateError(type: String) {
        try {
            when (type) {
                "division" -> { val x = 10 / 0 }
                "null" -> { val s: String? = null; s!!.length }
                "index" -> { val arr = arrayOf(1, 2); val x = arr[5] }
            }
        } catch (e: Exception) {
            log(LogLevel.ERROR, "Simulated $type error: ${e.message}")
        }
    }

    // --- Performance Monitoring ---
    private fun monitorPerformance(taskName: String, block: () -> Unit): Long {
        var elapsed = 0L
        elapsed = measureTimeMillis {
            block()
        }
        log(LogLevel.INFO, "Performance [$taskName]: $elapsed ms")
        return elapsed
    }

    // --- Example slow function ---
    private fun slowTask() {
        var sum = 0L
        for (i in 1..5_000_000) {
            sum += i
        }
    }

    // --- Memory Monitoring ---
    private fun getMemoryUsage(): String {
        val runtime = Runtime.getRuntime()
        val total = runtime.totalMemory() / (1024 * 1024) // MB
        val free = runtime.freeMemory() / (1024 * 1024)
        val used = total - free

        val message = "Memory Usage -> Used: ${used}MB, Free: ${free}MB, Total: ${total}MB"
        log(LogLevel.INFO, message)
        return message
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DebugAppUI()
        }
    }

    @Composable
    fun DebugAppUI() {
        var infoMessage by remember { mutableStateOf("Press a button to trigger an action") }
        var lastActionInfo by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(infoMessage)
            lastActionInfo?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(it)
            }
            Spacer(modifier = Modifier.height(20.dp))

            // --- Error Buttons ---
            Button(onClick = {
                lastActionInfo = null
                simulateError("division")
                infoMessage = "Division by zero simulated"
            }) {
                Text("Trigger Division Error")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = {
                lastActionInfo = null
                simulateError("null")
                infoMessage = "Null pointer simulated"
            }) {
                Text("Trigger Null Pointer")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = {
                lastActionInfo = null
                simulateError("index")
                infoMessage = "Array index error simulated"
            }) {
                Text("Trigger Array Index Error")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Performance Monitoring Button ---
            Button(onClick = {
                val elapsed = monitorPerformance("Slow Task") { slowTask() }
                lastActionInfo = "Last performance run: $elapsed ms"
                infoMessage = "Slow Task executed and monitored"
            }) {
                Text("Run Performance Test")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Memory Monitoring Button ---
            Button(onClick = {
                val memoryInfo = getMemoryUsage()
                lastActionInfo = memoryInfo
                infoMessage = "Memory usage updated"
            }) {
                Text("Check Memory Usage")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- Safe Global Error Simulation ---
            Button(onClick = {
                lastActionInfo = null
                infoMessage = "Simulating global exception safely..."
                try {
                    throw RuntimeException("Simulated global exception")
                } catch (e: Exception) {
                    log(LogLevel.ERROR, "Global exception simulated: ${e.message}")
                }
            }) {
                Text("Trigger Global Exception (Safe)")
            }
        }
    }
}
