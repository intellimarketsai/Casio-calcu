package com.example.mj12dsimulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorScreen() }
    }
}

private val bodyColor = Color(0xFF252729)
private val keyColor = Color(0xFF666A6B)
private val functionColor = Color(0xFF4A4E50)
private val operatorColor = Color(0xFF777B7C)
private val clearColor = Color(0xFF9B3D75)
private val lcdColor = Color(0xFFC8D0B8)

@Composable
fun CalculatorScreen() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("mj12d_simulator", android.content.Context.MODE_PRIVATE) }
    val engine = remember {
        CalculatorEngine().apply {
            restorePersistentState(
                preferences.getString("memory", "0") ?: "0",
                preferences.getString("grand_total", "0") ?: "0",
                preferences.getString("steps", "") ?: "",
                preferences.getString("runtime", "") ?: ""
            )
        }
    }
    var display by remember { mutableStateOf("0") }
    var operation by remember { mutableStateOf("") }
    var about by remember { mutableStateOf(false) }
    var indianFormat by remember { mutableStateOf(true) }
    var autoReview by remember { mutableStateOf(false) }

    fun formatted(raw: String): String {
        if (raw == "E") return raw
        val negative = raw.startsWith("-")
        val unsigned = raw.removePrefix("-")
        val parts = unsigned.split(".", limit = 2)
        val integer = parts[0]
        val grouped = if (indianFormat && integer.length > 3) {
            val tail = integer.takeLast(3)
            var head = integer.dropLast(3)
            val groups = mutableListOf<String>()
            while (head.length > 2) {
                groups.add(0, head.takeLast(2))
                head = head.dropLast(2)
            }
            if (head.isNotEmpty()) groups.add(0, head)
            groups.joinToString(",") + "," + tail
        } else integer.reversed().chunked(3).joinToString(",").reversed()
        return (if (negative) "−" else "") + grouped + if (parts.size > 1) ".${parts[1]}" else ""
    }

    fun refresh() {
        display = formatted(if (engine.error) "E" else engine.display)
        operation = if (engine.reviewIndex >= 0) {
            val step = engine.steps.getOrNull(engine.reviewIndex)
            when {
                step?.isResult == true -> "ANS"
                engine.reviewIndex == 0 -> "A"
                else -> engine.steps.getOrNull(engine.reviewIndex - 1)?.op?.symbol ?: ""
            }
        } else engine.pending?.symbol ?: ""
    }

    fun persist() {
        preferences.edit()
            .putString("memory", engine.memory.toPlainString())
            .putString("grand_total", engine.grandTotal.toPlainString())
            .putString("steps", engine.serializedSteps())
            .putString("runtime", engine.serializedRuntime())
            .apply()
    }

    fun tap(key: String) {
        if (key != "AUTO REVIEW") autoReview = false
        when (key) {
            in "0".."9" -> engine.digit(key)
            "00" -> engine.digit("00")
            "." -> engine.decimal()
            "+" -> engine.operator(Op.ADD)
            "−" -> engine.operator(Op.SUB)
            "×" -> engine.operator(Op.MUL)
            "÷" -> engine.operator(Op.DIV)
            "=" -> engine.equals()
            "%" -> engine.percent()
            "AC" -> engine.clearAll()
            "C" -> if (engine.reviewIndex >= 0) engine.exitReview() else engine.clearEntry()
            "▶" -> engine.backspace()
            "+/−" -> engine.sign()
            "MRC" -> engine.memoryRecallOrClear()
            "M+" -> engine.memoryAdd()
            "M−" -> engine.memorySubtract()
            "GT" -> engine.gt()
            "√" -> engine.squareRoot()
            "MU" -> engine.markUp()
            "DISP" -> indianFormat = !indianFormat
            "▲" -> engine.review(-1)
            "▼" -> engine.review(1)
            "CORRECT" -> engine.toggleCorrection()
            "AUTO REVIEW" -> {
                if (!autoReview && engine.steps.lastOrNull()?.isResult == true) {
                    engine.startAutoReview()
                    autoReview = true
                } else autoReview = false
            }
        }
        refresh()
        persist()
    }

    LaunchedEffect(Unit) { refresh() }

    LaunchedEffect(autoReview, engine.reviewIndex) {
        if (autoReview && engine.steps.lastOrNull()?.isResult == true) {
            delay(650)
            engine.review(1)
            refresh()
            if (engine.reviewIndex >= engine.steps.lastIndex) autoReview = false
        } else if (autoReview) {
            autoReview = false
        }
    }

    MaterialTheme {
        Box(
            Modifier.fillMaxSize().background(Color(0xFF111314)).padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxWidth().fillMaxHeight().background(bodyColor, RoundedCornerShape(22.dp))
                    .border(2.dp, Color(0xFF45494A), RoundedCornerShape(22.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("MJ-12D", color = Color(0xFFE0E0DC), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.width(82.dp).height(17.dp).background(Color(0xFF080A0A), RoundedCornerShape(2.dp)))
                    Spacer(Modifier.weight(1f))
                    Text("12 DIGITS", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Column(
                    Modifier.fillMaxWidth().background(lcdColor, RoundedCornerShape(5.dp))
                        .border(3.dp, Color(0xFF8D9690), RoundedCornerShape(5.dp)).padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            when {
                                engine.correcting -> "CRT"
                                engine.reviewIndex >= 0 -> "REV ${(engine.reviewIndex + 1).toString().padStart(2, '0')}"
                                else -> " "
                            },
                            color = Color(0xFF354139), fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                        Text(operation, color = Color(0xFF354139), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        display, Modifier.fillMaxWidth().padding(top = 5.dp),
                        textAlign = TextAlign.End, color = Color(0xFF1B2820),
                        fontSize = 36.sp, fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth().height(43.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    KeyButton("AUTO\nREVIEW", Modifier.weight(1.25f), functionColor, 10) { tap("AUTO REVIEW") }
                    KeyButton("CORRECT", Modifier.weight(1.1f), functionColor, 10) { tap("CORRECT") }
                    Column(Modifier.weight(2f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("150 STEPS CHECK", color = Color.LightGray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            KeyButton("▲", Modifier.weight(1f).height(27.dp), functionColor, 16) { tap("▲") }
                            KeyButton("▼", Modifier.weight(1f).height(27.dp), functionColor, 16) { tap("▼") }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().height(39.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("DISP", "▶", "+/−", "√", "MU", "GT").forEach { key ->
                        KeyButton(key, Modifier.weight(1f).fillMaxHeight(), functionColor, if (key.length > 2) 10 else 15) { tap(key) }
                    }
                }
                Spacer(Modifier.height(7.dp))
                val topRows = listOf(
                    listOf("7", "8", "9", "%", "C", "AC"),
                    listOf("4", "5", "6", "×", "÷", "MRC")
                )
                topRows.forEachIndexed { index, row ->
                    Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        row.forEach { key ->
                            val color = when (key) {
                                "C", "AC" -> clearColor
                                "×", "÷" -> operatorColor
                                else -> keyColor
                            }
                            KeyButton(key, Modifier.weight(1f).fillMaxHeight(), color, if (key.length > 2) 12 else 19) { tap(key) }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                }
                Row(Modifier.fillMaxWidth().weight(2f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Column(Modifier.weight(3f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("1", "2", "3").forEach { KeyButton(it, Modifier.weight(1f).fillMaxHeight(), keyColor, 19) { tap(it) } }
                        }
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("0", "00", ".").forEach { KeyButton(it, Modifier.weight(1f).fillMaxHeight(), keyColor, 19) { tap(it) } }
                        }
                    }
                    KeyButton("+", Modifier.weight(1f).fillMaxHeight(), operatorColor, 26) { tap("+") }
                    Column(Modifier.weight(2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            KeyButton("−", Modifier.weight(1f).fillMaxHeight(), operatorColor, 19) { tap("−") }
                            KeyButton("M−", Modifier.weight(1f).fillMaxHeight(), keyColor, 15) { tap("M−") }
                        }
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            KeyButton("=", Modifier.weight(1f).fillMaxHeight(), operatorColor, 20) { tap("=") }
                            KeyButton("M+", Modifier.weight(1f).fillMaxHeight(), keyColor, 15) { tap("M+") }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("UNOFFICIAL SIMULATOR", color = Color(0xFF9DA19F), fontSize = 8.sp)
                    TextButton(onClick = { about = true }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                        Text("ABOUT", color = Color.LightGray, fontSize = 9.sp)
                    }
                }
            }
        }
        if (about) {
            AlertDialog(
                onDismissRequest = { about = false },
                confirmButton = { TextButton(onClick = { about = false }) { Text("CLOSE") } },
                title = { Text("MJ-12D Simulator") },
                text = { Text("Unofficial educational calculator simulator. Not affiliated with or endorsed by Casio.") }
            )
        }
    }
}

@Composable
private fun KeyButton(label: String, modifier: Modifier, color: Color, fontSize: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.border(1.dp, Color(0xFF17191A), RoundedCornerShape(6.dp)),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        contentPadding = PaddingValues(1.dp)
    ) {
        Text(label, fontSize = fontSize.sp, lineHeight = (fontSize + 1).sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}
