package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.domain.CalcMode
import `in`.satishyadav.ganakayantram.domain.DisplayFormat
import `in`.satishyadav.ganakayantram.domain.EqnSolution
import `in`.satishyadav.ganakayantram.domain.EquationSolver
import `in`.satishyadav.ganakayantram.domain.ExpressionParser
import `in`.satishyadav.ganakayantram.domain.MatrixData
import `in`.satishyadav.ganakayantram.domain.NumberFormatter
import `in`.satishyadav.ganakayantram.domain.RegType
import `in`.satishyadav.ganakayantram.domain.ScientificConstant
import `in`.satishyadav.ganakayantram.domain.ScientificConstants
import `in`.satishyadav.ganakayantram.domain.StatisticsEngine
import `in`.satishyadav.ganakayantram.domain.UnitConversion
import `in`.satishyadav.ganakayantram.domain.Vector3
import `in`.satishyadav.ganakayantram.ui.CalculatorUiState
import java.math.BigDecimal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModePickerDialog(
    currentMode: CalcMode,
    currentRegType: RegType,
    onSelectMode: (CalcMode) -> Unit,
    onSelectRegType: (RegType) -> Unit,
    onOpenDisp: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("fx-991MS MODE", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalcMode.entries.forEach { mode ->
                        FilterChip(
                            selected = mode == currentMode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }

                HorizontalDivider()
                Text("Regression Model (REG)", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RegType.entries.forEach { reg ->
                        FilterChip(
                            selected = currentMode == CalcMode.REG && currentRegType == reg,
                            onClick = {
                                onSelectRegType(reg)
                                onDismiss()
                            },
                            label = { Text("${reg.label}: ${reg.formula}", fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenDisp) { Text("FIX / SCI / NORM") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun DisplayFormatDialog(
    current: DisplayFormat,
    onSelect: (DisplayFormat) -> Unit,
    onDismiss: () -> Unit
) {
    var digits by remember {
        mutableIntStateOf(
            when (current) {
                is DisplayFormat.FIX -> current.places
                is DisplayFormat.SCI -> current.sigDigits
                is DisplayFormat.NORM -> 3
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Number Display Format", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Digits / Places: $digits", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..5).forEach { n ->
                        FilterChip(selected = digits == n, onClick = { digits = n }, label = { Text("$n") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (6..9).forEach { n ->
                        FilterChip(selected = digits == n, onClick = { digits = n }, label = { Text("$n") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onSelect(DisplayFormat.FIX(digits)) }) { Text("FIX $digits") }
                    Button(onClick = { onSelect(DisplayFormat.SCI(digits.coerceAtLeast(1))) }) {
                        Text("SCI ${digits.coerceAtLeast(1)}")
                    }
                    OutlinedButton(onClick = { onSelect(DisplayFormat.NORM) }) { Text("NORM") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun ConstConvDialog(
    initialTab: Int = 0,
    onInsertConstant: (ScientificConstant) -> Unit,
    onApplyConversion: (UnitConversion) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(initialTab) }
    var query by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("fx-991MS Constants & Conversions", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("40 Constants") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Conversions") })
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter by code, symbol, or name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (tab == 0) {
                        val filtered = ScientificConstants.constants.filter {
                            query.isBlank() ||
                                it.number.contains(query, true) ||
                                it.symbol.contains(query, true) ||
                                it.name.contains(query, true)
                        }
                        items(filtered, key = { it.number }) { c ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onInsertConstant(c) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${c.number}: ${c.symbol} — ${c.name}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("${c.value} ${c.unit}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    } else {
                        val filtered = ScientificConstants.conversions.filter {
                            query.isBlank() ||
                                it.code.contains(query, true) ||
                                it.label.contains(query, true)
                        }
                        items(filtered, key = { it.code }) { conv ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onApplyConversion(conv) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${conv.code}: ${conv.label}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Convert Ans", fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun StatisticsDialog(
    state: CalculatorUiState,
    onAddPoint: (Double, Double) -> Unit,
    onRemovePoint: (Int) -> Unit,
    onClearPoints: () -> Unit,
    onSelectRegType: (RegType) -> Unit,
    onPublishResult: (String, Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var xInput by remember { mutableStateOf("") }
    var yInput by remember { mutableStateOf("0") }
    val isReg = state.calcMode == CalcMode.REG
    val singleStats = StatisticsEngine.computeSingleVar(state.sdPoints)
    val regResult = if (isReg) StatisticsEngine.computeRegression(state.sdPoints, state.regType) else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                if (isReg) "REG (${state.regType.label}: ${state.regType.formula})" else "SD Single-Variable Statistics",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isReg) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RegType.entries.take(3).forEach { r ->
                            FilterChip(selected = state.regType == r, onClick = { onSelectRegType(r) }, label = { Text(r.label) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RegType.entries.drop(3).forEach { r ->
                            FilterChip(selected = state.regType == r, onClick = { onSelectRegType(r) }, label = { Text(r.label) })
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = xInput,
                        onValueChange = { xInput = it },
                        label = { Text("x") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (isReg) {
                        OutlinedTextField(
                            value = yInput,
                            onValueChange = { yInput = it },
                            label = { Text("y") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(onClick = {
                        val x = xInput.toDoubleOrNull() ?: return@Button
                        val y = if (isReg) (yInput.toDoubleOrNull() ?: 0.0) else 0.0
                        onAddPoint(x, y)
                        xInput = ""
                    }) {
                        Text("DT+")
                    }
                }

                if (state.sdPoints.isNotEmpty()) {
                    Text("Data (${state.sdPoints.size} pts): " +
                        state.sdPoints.mapIndexed { idx, p ->
                            if (isReg) "${idx + 1}:(${p.x},${p.y})" else "${idx + 1}:${p.x}"
                        }.joinToString("  "),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onRemovePoint(state.sdPoints.lastIndex) }) { Text("Remove Last") }
                        OutlinedButton(onClick = onClearPoints) { Text("Clear Data") }
                    }
                }

                HorizontalDivider()

                if (singleStats != null) {
                    Text(
                        "n=${singleStats.n}   Σx=${NumberFormatter.formatDouble(singleStats.sumX)}   Σx²=${NumberFormatter.formatDouble(singleStats.sumX2)}\n" +
                            "x̄=${NumberFormatter.formatDouble(singleStats.meanX)}   xσn=${NumberFormatter.formatDouble(singleStats.popStdDevX)}   " +
                            "xσn-1=${singleStats.sampleStdDevX?.let { NumberFormatter.formatDouble(it) } ?: "—"}",
                        fontSize = 12.sp
                    )
                } else {
                    Text("Add at least 1 data point with DT+.", fontSize = 12.sp)
                }

                if (regResult != null) {
                    HorizontalDivider()
                    Text(
                        "ȳ=${NumberFormatter.formatDouble(regResult.meanY)}   Σxy=${NumberFormatter.formatDouble(regResult.sumXY)}\n" +
                            "A=${NumberFormatter.formatDouble(regResult.a)}   B=${NumberFormatter.formatDouble(regResult.b)}" +
                            (regResult.c?.let { "   C=${NumberFormatter.formatDouble(it)}" } ?: "") +
                            (regResult.r?.let { "\nr=${NumberFormatter.formatDouble(it)}" } ?: ""),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            if (regResult != null) {
                TextButton(onClick = {
                    onPublishResult("A=${NumberFormatter.formatDouble(regResult.a)}, B=${NumberFormatter.formatDouble(regResult.b)}", regResult.b)
                    onDismiss()
                }) { Text("Send B to Calc") }
            } else if (singleStats != null) {
                TextButton(onClick = {
                    onPublishResult("x̄=${NumberFormatter.formatDouble(singleStats.meanX)}", singleStats.meanX)
                    onDismiss()
                }) { Text("Send x̄ to Calc") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun EquationSolverDialog(
    onPublishResult: (String, Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val inputs = remember { mutableStateMapOf<String, String>() }
    var output by remember { mutableStateOf<String?>(null) }
    var firstRoot by remember { mutableStateOf<Double?>(null) }

    fun num(k: String): Double = inputs[k]?.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("EQN Solver", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0; output = null }, text = { Text("2-Var") })
                    Tab(selected = tab == 1, onClick = { tab = 1; output = null }, text = { Text("3-Var") })
                    Tab(selected = tab == 2, onClick = { tab = 2; output = null }, text = { Text("Quad") })
                    Tab(selected = tab == 3, onClick = { tab = 3; output = null }, text = { Text("Cubic") })
                }

                when (tab) {
                    0 -> {
                        Text("a₁x + b₁y = c₁   &   a₂x + b₂y = c₂", fontSize = 12.sp)
                        CoeffRow(listOf("a1", "b1", "c1"), inputs)
                        CoeffRow(listOf("a2", "b2", "c2"), inputs)
                    }
                    1 -> {
                        Text("aₙx + bₙy + cₙz = dₙ", fontSize = 12.sp)
                        CoeffRow(listOf("a1", "b1", "c1", "d1"), inputs)
                        CoeffRow(listOf("a2", "b2", "c2", "d2"), inputs)
                        CoeffRow(listOf("a3", "b3", "c3", "d3"), inputs)
                    }
                    2 -> {
                        Text("ax² + bx + c = 0", fontSize = 12.sp)
                        CoeffRow(listOf("a", "b", "c"), inputs)
                    }
                    3 -> {
                        Text("ax³ + bx² + cx + d = 0", fontSize = 12.sp)
                        CoeffRow(listOf("a", "b", "c", "d"), inputs)
                    }
                }

                Button(
                    onClick = {
                        val sol = when (tab) {
                            0 -> EquationSolver.solveLinear2(num("a1"), num("b1"), num("c1"), num("a2"), num("b2"), num("c2"))
                            1 -> EquationSolver.solveLinear3(
                                arrayOf(
                                    doubleArrayOf(num("a1"), num("b1"), num("c1")),
                                    doubleArrayOf(num("a2"), num("b2"), num("c2")),
                                    doubleArrayOf(num("a3"), num("b3"), num("c3"))
                                ),
                                doubleArrayOf(num("d1"), num("d2"), num("d3"))
                            )
                            2 -> EquationSolver.solveQuadratic(num("a"), num("b"), num("c"))
                            else -> EquationSolver.solveCubic(num("a"), num("b"), num("c"), num("d"))
                        }
                        when (sol) {
                            is EqnSolution.Linear2 -> {
                                firstRoot = sol.x
                                output = "x = ${NumberFormatter.formatDouble(sol.x)}, y = ${NumberFormatter.formatDouble(sol.y)}"
                            }
                            is EqnSolution.Linear3 -> {
                                firstRoot = sol.x
                                output = "x = ${NumberFormatter.formatDouble(sol.x)}, y = ${NumberFormatter.formatDouble(sol.y)}, z = ${NumberFormatter.formatDouble(sol.z)}"
                            }
                            is EqnSolution.PolynomialRoots -> {
                                firstRoot = sol.roots.firstOrNull()?.re
                                output = sol.roots.mapIndexed { idx, r ->
                                    "x${idx + 1} = ${NumberFormatter.formatComplex(r)}"
                                }.joinToString("\n")
                            }
                            is EqnSolution.Error -> {
                                firstRoot = null
                                output = sol.message
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Solve Equation")
                }

                output?.let {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = it,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (output != null) {
                TextButton(onClick = {
                    onPublishResult(output!!.replace('\n', ';'), firstRoot)
                    onDismiss()
                }) { Text("Send to Display") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun CoeffRow(keys: List<String>, inputs: MutableMap<String, String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        keys.forEach { k ->
            OutlinedTextField(
                value = inputs[k] ?: "",
                onValueChange = { inputs[k] = it },
                label = { Text(k, fontSize = 11.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MatrixVectorDialog(
    state: CalculatorUiState,
    onUpdateMatrix: (String, MatrixData) -> Unit,
    onUpdateVector: (String, Vector3) -> Unit,
    onPublishResult: (String, Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var tab by remember { mutableIntStateOf(if (state.calcMode == CalcMode.VCT) 1 else 0) }
    var selectedMat by remember { mutableStateOf("MatA") }
    var selectedVct by remember { mutableStateOf("VctA") }
    var resultText by remember { mutableStateOf<String?>(null) }

    val mat = state.matrices[selectedMat] ?: MatrixData.zero(2, 2)
    val cells = remember(selectedMat, mat.rows, mat.cols) {
        mutableStateListOf(*mat.values.map { NumberFormatter.formatDouble(it) }.toTypedArray())
    }

    val vct = state.vectors[selectedVct] ?: Vector3.ZERO
    var vx by remember(selectedVct) { mutableStateOf(NumberFormatter.formatDouble(vct.x)) }
    var vy by remember(selectedVct) { mutableStateOf(NumberFormatter.formatDouble(vct.y)) }
    var vz by remember(selectedVct) { mutableStateOf(NumberFormatter.formatDouble(vct.z)) }

    fun saveActiveMatrix() {
        val nums = cells.map { it.toDoubleOrNull() ?: 0.0 }
        onUpdateMatrix(selectedMat, MatrixData(mat.rows, mat.cols, nums))
    }

    fun saveActiveVector() {
        onUpdateVector(selectedVct, Vector3(vx.toDoubleOrNull() ?: 0.0, vy.toDoubleOrNull() ?: 0.0, vz.toDoubleOrNull() ?: 0.0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("MAT & VCT Workspace", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0; resultText = null }, text = { Text("Matrix (≤3×3)") })
                    Tab(selected = tab == 1, onClick = { tab = 1; resultText = null }, text = { Text("Vector (3D)") })
                }

                if (tab == 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("MatA", "MatB", "MatC").forEach { name ->
                            FilterChip(
                                selected = selectedMat == name,
                                onClick = { saveActiveMatrix(); selectedMat = name },
                                label = { Text(name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Size:", fontSize = 12.sp)
                        listOf(1 to 1, 2 to 2, 3 to 3, 2 to 3, 3 to 2).forEach { (r, c) ->
                            FilterChip(
                                selected = mat.rows == r && mat.cols == c,
                                onClick = { onUpdateMatrix(selectedMat, MatrixData.zero(r, c)) },
                                label = { Text("${r}×$c", fontSize = 11.sp) }
                            )
                        }
                    }

                    for (r in 0 until mat.rows) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (c in 0 until mat.cols) {
                                val idx = r * mat.cols + c
                                OutlinedTextField(
                                    value = cells.getOrElse(idx) { "0" },
                                    onValueChange = { if (idx < cells.size) cells[idx] = it },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = {
                            saveActiveMatrix()
                            val mA = state.matrices["MatA"]!!
                            val mB = state.matrices["MatB"]!!
                            resultText = runCatching { formatMatrix(mA + mB) }.getOrElse { it.message }
                        }, modifier = Modifier.weight(1f)) { Text("A+B", fontSize = 12.sp) }
                        Button(onClick = {
                            saveActiveMatrix()
                            val mA = state.matrices["MatA"]!!
                            val mB = state.matrices["MatB"]!!
                            resultText = runCatching { formatMatrix(mA * mB) }.getOrElse { it.message }
                        }, modifier = Modifier.weight(1f)) { Text("A×B", fontSize = 12.sp) }
                        Button(onClick = {
                            saveActiveMatrix()
                            val m = MatrixData(mat.rows, mat.cols, cells.map { it.toDoubleOrNull() ?: 0.0 })
                            resultText = runCatching { "Det = ${NumberFormatter.formatDouble(m.determinant())}" }.getOrElse { it.message }
                        }, modifier = Modifier.weight(1f)) { Text("Det", fontSize = 12.sp) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            saveActiveMatrix()
                            val m = MatrixData(mat.rows, mat.cols, cells.map { it.toDoubleOrNull() ?: 0.0 })
                            resultText = formatMatrix(m.transpose())
                        }, modifier = Modifier.weight(1f)) { Text("Trn", fontSize = 12.sp) }
                        OutlinedButton(onClick = {
                            saveActiveMatrix()
                            val m = MatrixData(mat.rows, mat.cols, cells.map { it.toDoubleOrNull() ?: 0.0 })
                            resultText = runCatching { formatMatrix(m.inverse()) }.getOrElse { it.message }
                        }, modifier = Modifier.weight(1f)) { Text("Inv⁻¹", fontSize = 12.sp) }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VctA", "VctB", "VctC").forEach { name ->
                            FilterChip(
                                selected = selectedVct == name,
                                onClick = { saveActiveVector(); selectedVct = name },
                                label = { Text(name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = vx, onValueChange = { vx = it }, label = { Text("x") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = vy, onValueChange = { vy = it }, label = { Text("y") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = vz, onValueChange = { vz = it }, label = { Text("z") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = {
                            saveActiveVector()
                            val vA = state.vectors["VctA"]!!
                            val vB = state.vectors["VctB"]!!
                            resultText = "A·B = ${NumberFormatter.formatDouble(vA.dot(vB))}"
                        }, modifier = Modifier.weight(1f)) { Text("A·B", fontSize = 12.sp) }
                        Button(onClick = {
                            saveActiveVector()
                            val vA = state.vectors["VctA"]!!
                            val vB = state.vectors["VctB"]!!
                            val c = vA.cross(vB)
                            resultText = "A×B = (${NumberFormatter.formatDouble(c.x)}, ${NumberFormatter.formatDouble(c.y)}, ${NumberFormatter.formatDouble(c.z)})"
                        }, modifier = Modifier.weight(1f)) { Text("A×B", fontSize = 12.sp) }
                        Button(onClick = {
                            saveActiveVector()
                            val cur = Vector3(vx.toDoubleOrNull() ?: 0.0, vy.toDoubleOrNull() ?: 0.0, vz.toDoubleOrNull() ?: 0.0)
                            resultText = "|$selectedVct| = ${NumberFormatter.formatDouble(cur.magnitude)}"
                        }, modifier = Modifier.weight(1f)) { Text("|V|", fontSize = 12.sp) }
                    }
                }

                resultText?.let {
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth()) {
                        Text(it, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        },
        confirmButton = {
            if (resultText != null) {
                TextButton(onClick = {
                    onPublishResult(resultText!!.replace('\n', ' '), null)
                    onDismiss()
                }) { Text("Send to Display") }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (tab == 0) saveActiveMatrix() else saveActiveVector()
                onDismiss()
            }) { Text("Done") }
        }
    )
}

private fun formatMatrix(m: MatrixData): String = buildString {
    for (r in 0 until m.rows) {
        append("[ ")
        for (c in 0 until m.cols) {
            append(NumberFormatter.formatDouble(m[r, c]))
            if (c < m.cols - 1) append(", ")
        }
        append(" ]")
        if (r < m.rows - 1) append("\n")
    }
}

@Composable
fun CalcSolveDialog(
    state: CalculatorUiState,
    onEvaluateCalc: (Map<String, BigDecimal>) -> Unit,
    onSolveForX: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val detectedVars = remember(state.expression) {
        ExpressionParser.extractVariables(state.expression).ifEmpty { listOf("X") }
    }
    val values = remember(state.expression) {
        mutableStateMapOf<String, String>().apply {
            detectedVars.forEach { v ->
                this[v] = NumberFormatter.formatScalar(state.variables[v] ?: BigDecimal.ZERO)
            }
        }
    }
    var guess by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("CALC & SOLVE", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = state.expression.ifEmpty { "Enter an expression with variables (e.g. X^2 − 4)" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                detectedVars.forEach { v ->
                    OutlinedTextField(
                        value = values[v] ?: "0",
                        onValueChange = { values[v] = it },
                        label = { Text("Variable $v") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = guess,
                    onValueChange = { guess = it },
                    label = { Text("SOLVE initial guess for X") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = {
                    val map = values.mapValues { (_, s) -> s.toBigDecimalOrNull() ?: BigDecimal.ZERO }
                    onEvaluateCalc(map)
                }) { Text("CALC") }
                Button(onClick = {
                    onSolveForX(guess.toDoubleOrNull() ?: 1.0)
                }) { Text("SOLVE X") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
