package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

@Composable
fun CalculatorsScreen(
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {}
) {
    val tabs = listOf("Scientific", "GPA & %", "Unit Converter", "Equations")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBg,
            contentColor = ElectricCyan,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    text = { Text(title) },
                    modifier = Modifier.testTag("calc_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> ScientificCalculatorPane()
            1 -> GpaCalculatorPane()
            2 -> UnitConverterPane()
            3 -> EquationSolverPane()
        }
    }
}

@Composable
private fun ScientificCalculatorPane() {
    var expression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("0") }
    var useDegrees by remember { mutableStateOf(true) }
    val history = remember { mutableStateListOf<Pair<String, String>>() }

    fun tryPreview(expr: String) {
        if (expr.isBlank()) {
            resultText = "0"
            return
        }
        resultText = try {
            MathExpressionEvaluator.formatResult(MathExpressionEvaluator.evaluate(expr, useDegrees))
        } catch (_: Exception) {
            "..."
        }
    }

    fun appendToken(token: String) {
        expression += token
        tryPreview(expression)
    }

    fun evaluateNow() {
        if (expression.isBlank()) return
        try {
            val formatted = MathExpressionEvaluator.formatResult(
                MathExpressionEvaluator.evaluate(expression, useDegrees)
            )
            history.add(0, expression to formatted)
            if (history.size > 15) history.removeAt(history.lastIndex)
            resultText = formatted
            expression = formatted
        } catch (e: Exception) {
            resultText = "Error"
        }
    }

    val sciRows = listOf(
        listOf("sin(", "cos(", "tan(", "√(", "^"),
        listOf("log(", "ln(", "(", ")", "π"),
        listOf("7", "8", "9", "÷", "DEL"),
        listOf("4", "5", "6", "×", "C"),
        listOf("1", "2", "3", "−", "%"),
        listOf("0", ".", "e", "+", "=")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = ElectricCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = if (useDegrees) "MODE: DEG" else "MODE: RAD",
                        color = CyberGold
                    )
                    FilterChip(
                        selected = useDegrees,
                        onClick = {
                            useDegrees = !useDegrees
                            tryPreview(expression)
                        },
                        label = { Text(if (useDegrees) "Switch to RAD" else "Switch to DEG") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = expression.ifBlank { "0" },
                    fontFamily = MonoFontFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_expression_text")
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = resultText,
                    fontFamily = MonoFontFamily,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calc_result_text")
                )
            }
        }

        items(sciRows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isEqual = key == "="
                    val isClear = key == "C" || key == "DEL"
                    val isOp = key in listOf("+", "−", "×", "÷", "^", "%")
                    val bgColor = when {
                        isEqual -> ElectricCyan
                        isClear -> CrimsonAlert.copy(alpha = 0.2f)
                        isOp -> ObsidianCardElevated
                        else -> ObsidianCard
                    }
                    val fgColor = when {
                        isEqual -> Color(0xFF002026)
                        isClear -> CrimsonAlert
                        isOp -> ElectricCyan
                        else -> MaterialTheme.colorScheme.onBackground
                    }
                    Surface(
                        onClick = {
                            when (key) {
                                "C" -> {
                                    expression = ""
                                    resultText = "0"
                                }
                                "DEL" -> {
                                    if (expression.isNotEmpty()) {
                                        expression = expression.dropLast(1)
                                        tryPreview(expression)
                                    }
                                }
                                "=" -> evaluateNow()
                                else -> appendToken(key)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("calc_key_$key"),
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = 0.6f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = key,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = fgColor,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        if (history.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text("Recent Calculations", style = MaterialTheme.typography.titleMedium)
            }
            items(history) { (expr, ans) ->
                Surface(
                    onClick = {
                        expression = expr
                        resultText = ans
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(expr, fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("= $ans", fontFamily = MonoFontFamily, color = NeonEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class SubjectGradeRow(
    val id: Int,
    val name: String,
    val credits: String,
    val marksPercent: String
)

@Composable
private fun GpaCalculatorPane() {
    var nextId by remember { mutableIntStateOf(4) }
    val rows = remember {
        mutableStateListOf(
            SubjectGradeRow(1, "Mathematics", "4", "92"),
            SubjectGradeRow(2, "Physics", "4", "86"),
            SubjectGradeRow(3, "Computer Science", "3", "95")
        )
    }

    val totalCredits = rows.sumOf { it.credits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0 }
    val weightedMarks = rows.sumOf {
        val c = it.credits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val m = it.marksPercent.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
        c * m
    }
    val overallPercent = if (totalCredits > 0) weightedMarks / totalCredits else 0.0
    val cgpa10 = overallPercent / 9.5
    val gpa4 = (overallPercent / 100.0) * 4.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = NeonEmerald) {
                Text("Academic Performance Summary", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Percentage", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format("%.2f%%", overallPercent), fontFamily = MonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ElectricCyan)
                    }
                    Column {
                        Text("CGPA (10-pt)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format("%.2f", cgpa10.coerceAtMost(10.0)), fontFamily = MonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NeonEmerald)
                    }
                    Column {
                        Text("GPA (4.0)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format("%.2f", gpa4), fontFamily = MonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CyberGold)
                    }
                }
            }
        }

        items(rows, key = { it.id }) { row ->
            TasleemGlassCard(accentColor = ElectricCyan) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = row.name,
                        onValueChange = { v ->
                            val idx = rows.indexOfFirst { it.id == row.id }
                            if (idx >= 0) rows[idx] = row.copy(name = v)
                        },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = row.credits,
                        onValueChange = { v ->
                            val idx = rows.indexOfFirst { it.id == row.id }
                            if (idx >= 0) rows[idx] = row.copy(credits = v)
                        },
                        label = { Text("Cr") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(0.6f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = row.marksPercent,
                        onValueChange = { v ->
                            val idx = rows.indexOfFirst { it.id == row.id }
                            if (idx >= 0) rows[idx] = row.copy(marksPercent = v)
                        },
                        label = { Text("%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(0.75f)
                    )
                    IconButton(onClick = { if (rows.size > 1) rows.remove(row) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove subject", tint = CrimsonAlert)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    rows.add(SubjectGradeRow(nextId++, "Subject $nextId", "3", "85"))
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF002026))
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add Subject Row")
            }
        }
    }
}

@Composable
private fun UnitConverterPane() {
    val categories = listOf("Length", "Mass", "Temperature", "Data", "Speed")
    var selectedCategory by remember { mutableStateOf("Length") }
    var inputValue by remember { mutableStateOf("100") }

    val unitsByCategory = mapOf(
        "Length" to listOf("Meters (m)" to 1.0, "Kilometers (km)" to 1000.0, "Centimeters (cm)" to 0.01, "Miles (mi)" to 1609.344, "Feet (ft)" to 0.3048),
        "Mass" to listOf("Kilograms (kg)" to 1.0, "Grams (g)" to 0.001, "Pounds (lb)" to 0.453592, "Ounces (oz)" to 0.0283495),
        "Data" to listOf("Megabytes (MB)" to 1.0, "Kilobytes (KB)" to 0.0009765625, "Gigabytes (GB)" to 1024.0, "Terabytes (TB)" to 1048576.0),
        "Speed" to listOf("m/s" to 1.0, "km/h" to 0.277778, "mph" to 0.44704, "Knots" to 0.514444)
    )

    var fromIndex by remember(selectedCategory) { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = { Text("Value to Convert") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        val num = inputValue.toDoubleOrNull() ?: 0.0
        if (selectedCategory == "Temperature") {
            val tempUnits = listOf("Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)")
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tempUnits.indices.toList()) { i ->
                        FilterChip(
                            selected = fromIndex == i,
                            onClick = { fromIndex = i },
                            label = { Text("From ${tempUnits[i]}") }
                        )
                    }
                }
            }
            val celsius = when (fromIndex) {
                0 -> num
                1 -> (num - 32.0) * 5.0 / 9.0
                else -> num - 273.15
            }
            val results = listOf(
                "Celsius (°C)" to celsius,
                "Fahrenheit (°F)" to (celsius * 9.0 / 5.0 + 32.0),
                "Kelvin (K)" to (celsius + 273.15)
            )
            items(results) { (label, valOut) ->
                TasleemGlassCard(accentColor = CyberGold) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        Text(String.format("%.4f", valOut), fontFamily = MonoFontFamily, color = ElectricCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val units = unitsByCategory[selectedCategory].orEmpty()
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(units.indices.toList()) { i ->
                        FilterChip(
                            selected = fromIndex == i,
                            onClick = { fromIndex = i },
                            label = { Text("From ${units[i].first}") }
                        )
                    }
                }
            }
            val base = num * (units.getOrNull(fromIndex)?.second ?: 1.0)
            items(units) { (label, factor) ->
                val out = base / factor
                TasleemGlassCard(accentColor = ElectricCyan) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        Text(MathExpressionEvaluator.formatResult(out), fontFamily = MonoFontFamily, color = NeonEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EquationSolverPane() {
    var aText by remember { mutableStateOf("1") }
    var bText by remember { mutableStateOf("-5") }
    var cText by remember { mutableStateOf("6") }
    var radiusText by remember { mutableStateOf("7") }

    val a = aText.toDoubleOrNull() ?: 0.0
    val b = bText.toDoubleOrNull() ?: 0.0
    val c = cText.toDoubleOrNull() ?: 0.0
    val disc = b * b - 4 * a * c

    val quadSolution = when {
        a == 0.0 -> "Not quadratic (a must not be 0)"
        disc > 0 -> {
            val r1 = (-b + sqrt(disc)) / (2 * a)
            val r2 = (-b - sqrt(disc)) / (2 * a)
            "D = ${MathExpressionEvaluator.formatResult(disc)} (2 Real Roots)\nx₁ = ${MathExpressionEvaluator.formatResult(r1)}\nx₂ = ${MathExpressionEvaluator.formatResult(r2)}"
        }
        disc == 0.0 -> {
            val r = -b / (2 * a)
            "D = 0 (Equal Real Root)\nx = ${MathExpressionEvaluator.formatResult(r)}"
        }
        else -> {
            val real = -b / (2 * a)
            val imag = sqrt(abs(disc)) / (2 * a)
            "D = ${MathExpressionEvaluator.formatResult(disc)} (Complex Roots)\nx = ${MathExpressionEvaluator.formatResult(real)} ± ${MathExpressionEvaluator.formatResult(imag)}i"
        }
    }

    val r = (radiusText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = NeonViolet) {
                Text("Quadratic Solver (ax² + bx + c = 0)", style = MaterialTheme.typography.titleMedium, color = NeonViolet)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aText, onValueChange = { aText = it }, label = { Text("a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bText, onValueChange = { bText = it }, label = { Text("b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cText, onValueChange = { cText = it }, label = { Text("c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Surface(color = ObsidianBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(quadSolution, fontFamily = MonoFontFamily, color = ElectricCyan, modifier = Modifier.padding(12.dp))
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = CyberGold) {
                Text("Circle & Sphere Geometry Solver", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = radiusText,
                    onValueChange = { radiusText = it },
                    label = { Text("Radius (r)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                val area = PI * r * r
                val circ = 2 * PI * r
                val sphereVol = (4.0 / 3.0) * PI * r * r * r
                val sphereSa = 4 * PI * r * r
                Text("Circle Area: ${String.format("%.3f", area)}", fontFamily = MonoFontFamily, color = NeonEmerald)
                Text("Circumference: ${String.format("%.3f", circ)}", fontFamily = MonoFontFamily, color = ElectricCyan)
                Text("Sphere Volume: ${String.format("%.3f", sphereVol)}", fontFamily = MonoFontFamily, color = CyberGold)
                Text("Sphere Surface Area: ${String.format("%.3f", sphereSa)}", fontFamily = MonoFontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
