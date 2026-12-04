package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.domain.BitWidth
import `in`.satishyadav.ganakayantram.domain.BitwiseOp
import `in`.satishyadav.ganakayantram.domain.ConverterCategory
import `in`.satishyadav.ganakayantram.domain.NumberBase
import `in`.satishyadav.ganakayantram.domain.ProgrammerBaseEngine
import `in`.satishyadav.ganakayantram.domain.UnitConverterEngine
import `in`.satishyadav.ganakayantram.domain.UnitDef
import `in`.satishyadav.ganakayantram.ui.theme.LocalCalculatorKeyColors
import `in`.satishyadav.ganakayantram.util.HapticHelper
import java.math.BigDecimal

@Composable
fun UnitBaseConverterScreen(
    isLandscape: Boolean,
    haptic: HapticHelper,
    onCopyValue: (String) -> Unit,
    onRecordHistory: (expression: String, result: String, modeTag: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(ConverterCategory.LENGTH) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = if (isLandscape) 10.dp else 14.dp)
    ) {
        // Category Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp)
        ) {
            ConverterCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = {
                        haptic.tick()
                        selectedCategory = cat
                    },
                    label = {
                        Text(
                            text = if (cat == ConverterCategory.BASE) "Programmer Base" else cat.label,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (selectedCategory == ConverterCategory.BASE) {
            ProgrammerBaseView(
                isLandscape = isLandscape,
                haptic = haptic,
                onCopyValue = onCopyValue,
                onRecordHistory = onRecordHistory
            )
        } else {
            StandardUnitConverterView(
                category = selectedCategory,
                isLandscape = isLandscape,
                haptic = haptic,
                onCopyValue = onCopyValue
            )
        }
    }
}

@Composable
private fun StandardUnitConverterView(
    category: ConverterCategory,
    isLandscape: Boolean,
    haptic: HapticHelper,
    onCopyValue: (String) -> Unit
) {
    var useIec1024 by rememberSaveable { mutableStateOf(true) }
    val units = remember(category, useIec1024) { UnitConverterEngine.unitsFor(category, useIec1024) }

    var inputText by rememberSaveable(category) { mutableStateOf("1") }
    var fromIndex by rememberSaveable(category) { mutableIntStateOf(0) }
    var toIndex by rememberSaveable(category) { mutableIntStateOf(if (units.size > 1) 1 else 0) }

    val safeFrom = units[fromIndex.coerceIn(0, units.lastIndex)]
    val safeTo = units[toIndex.coerceIn(0, units.lastIndex)]
    val inputDecimal = inputText.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val primaryResult = remember(inputDecimal, safeFrom, safeTo, category) {
        UnitConverterEngine.formatConverted(
            UnitConverterEngine.convert(inputDecimal, safeFrom, safeTo, category)
        )
    }

    val allConversions = remember(inputDecimal, safeFrom, category, useIec1024) {
        UnitConverterEngine.convertToAll(inputDecimal, safeFrom, category, useIec1024)
    }

    val inputPanel: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = mod
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (category == ConverterCategory.DATA) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !useIec1024,
                            onClick = { haptic.tick(); useIec1024 = false },
                            label = { Text("SI (1000)", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = useIec1024,
                            onClick = { haptic.tick(); useIec1024 = true },
                            label = { Text("IEC (1024)", fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { next ->
                        if (next.length <= 24 && next.all { it.isDigit() || it == '.' || it == '-' }) {
                            inputText = next
                        }
                    },
                    label = { Text("From: ${safeFrom.name} (${safeFrom.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                // From unit quick pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(units.size) { idx ->
                        val u = units[idx]
                        FilterChip(
                            selected = idx == fromIndex,
                            onClick = { haptic.tick(); fromIndex = idx },
                            label = { Text(u.symbol, fontSize = 12.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "To: ${safeTo.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(onClick = {
                        haptic.tick()
                        val oldFrom = fromIndex
                        fromIndex = toIndex
                        toIndex = oldFrom
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Swap units",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                // Target primary result card (tap to copy)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onCopyValue(primaryResult) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$primaryResult ${safeTo.symbol}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            safeTo.note?.let {
                                Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(units.size) { idx ->
                        val u = units[idx]
                        FilterChip(
                            selected = idx == toIndex,
                            onClick = { haptic.tick(); toIndex = idx },
                            label = { Text(u.symbol, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }
    }

    val listPanel: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = mod
        ) {
            LazyColumn(
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(allConversions, key = { it.first.id }) { (unit, formatted) ->
                    UnitResultCard(
                        unit = unit,
                        formatted = formatted,
                        isSelected = unit.id == safeTo.id,
                        onClick = { onCopyValue(formatted) }
                    )
                }
            }
        }
    }

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            inputPanel(Modifier.weight(1f).fillMaxHeight())
            listPanel(Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            inputPanel(Modifier.fillMaxWidth())
            listPanel(Modifier.fillMaxWidth().weight(1f))
        }
    }
}

@Composable
private fun UnitResultCard(
    unit: UnitDef,
    formatted: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.background.copy(alpha = 0.8f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${unit.name} (${unit.symbol})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                unit.note?.let {
                    Text(
                        text = it,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = formatted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy ${unit.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ProgrammerBaseView(
    isLandscape: Boolean,
    haptic: HapticHelper,
    onCopyValue: (String) -> Unit,
    onRecordHistory: (String, String, String) -> Unit
) {
    val keyColors = LocalCalculatorKeyColors.current
    var activeBase by rememberSaveable { mutableStateOf(NumberBase.DEC) }
    var bitWidth by rememberSaveable { mutableStateOf(BitWidth.QWORD_64) }
    var signedDec by rememberSaveable { mutableStateOf(true) }
    var inputBuffer by rememberSaveable { mutableStateOf("0") }
    var currentValue by rememberSaveable { mutableLongStateOf(0L) }
    var pendingOperand by rememberSaveable { mutableStateOf<Long?>(null) }
    var pendingOp by rememberSaveable { mutableStateOf<BitwiseOp?>(null) }
    var resetOnNextDigit by rememberSaveable { mutableStateOf(false) }

    fun syncValueFromBuffer(buffer: String) {
        val parsed = ProgrammerBaseEngine.parseInBase(buffer, activeBase, bitWidth) ?: currentValue
        currentValue = parsed
    }

    fun switchBase(newBase: NumberBase) {
        activeBase = newBase
        val formatted = ProgrammerBaseEngine.formatInBase(currentValue, newBase, bitWidth, signedDec)
            .replace(" ", "")
        inputBuffer = formatted
        resetOnNextDigit = false
    }

    fun switchBitWidth(newWidth: BitWidth) {
        bitWidth = newWidth
        currentValue = ProgrammerBaseEngine.maskToWidth(currentValue, newWidth)
        inputBuffer = ProgrammerBaseEngine.formatInBase(currentValue, activeBase, newWidth, signedDec)
            .replace(" ", "")
    }

    fun appendDigit(ch: Char) {
        if (!ProgrammerBaseEngine.isDigitValidForBase(ch, activeBase)) return
        val nextBuf = if (resetOnNextDigit || inputBuffer == "0") {
            resetOnNextDigit = false
            ch.toString()
        } else {
            inputBuffer + ch
        }
        val parsed = ProgrammerBaseEngine.parseInBase(nextBuf, activeBase, bitWidth)
        if (parsed != null) {
            inputBuffer = nextBuf
            currentValue = parsed
        }
    }

    fun backspace() {
        val next = if (inputBuffer.length <= 1 || (inputBuffer.length == 2 && inputBuffer.startsWith("-"))) {
            "0"
        } else {
            inputBuffer.dropLast(1)
        }
        inputBuffer = next
        syncValueFromBuffer(next)
    }

    fun clearAll() {
        inputBuffer = "0"
        currentValue = 0L
        pendingOperand = null
        pendingOp = null
        resetOnNextDigit = false
    }

    fun toggleSign() {
        if (activeBase != NumberBase.DEC) return
        val negated = ProgrammerBaseEngine.maskToWidth(-ProgrammerBaseEngine.toSignedInWidth(currentValue, bitWidth), bitWidth)
        currentValue = negated
        inputBuffer = ProgrammerBaseEngine.formatInBase(negated, activeBase, bitWidth, signedDec)
    }

    fun evaluatePending() {
        val left = pendingOperand ?: return
        val op = pendingOp ?: return
        val result = ProgrammerBaseEngine.applyBinaryOp(left, currentValue, op, bitWidth, signedShift = signedDec)
        val expr = "${ProgrammerBaseEngine.formatInBase(left, activeBase, bitWidth, signedDec)} ${op.symbol} ${
            ProgrammerBaseEngine.formatInBase(currentValue, activeBase, bitWidth, signedDec)
        } (${activeBase.label})"
        val resFormatted = ProgrammerBaseEngine.formatInBase(result, activeBase, bitWidth, signedDec)
        onRecordHistory(expr, resFormatted, "PROG")

        currentValue = result
        inputBuffer = resFormatted.replace(" ", "")
        pendingOperand = null
        pendingOp = null
        resetOnNextDigit = true
    }

    fun pushBitwiseOp(op: BitwiseOp) {
        if (pendingOperand != null && !resetOnNextDigit) {
            evaluatePending()
        }
        pendingOperand = currentValue
        pendingOp = op
        resetOnNextDigit = true
    }

    fun applyNot() {
        val result = ProgrammerBaseEngine.applyUnaryNot(currentValue, bitWidth)
        val expr = "NOT ${ProgrammerBaseEngine.formatInBase(currentValue, activeBase, bitWidth, signedDec)} (${bitWidth.label})"
        val resStr = ProgrammerBaseEngine.formatInBase(result, activeBase, bitWidth, signedDec)
        onRecordHistory(expr, resStr, "PROG")
        currentValue = result
        inputBuffer = resStr.replace(" ", "")
        resetOnNextDigit = true
    }

    val displayPanel: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = mod
        ) {
            Column(
                modifier = Modifier.padding(10.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Bit-width & Signed/Unsigned bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BitWidth.entries.forEach { w ->
                        Surface(
                            onClick = { haptic.tick(); switchBitWidth(w) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (bitWidth == w) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 5.dp)) {
                                Text(
                                    text = w.label.substringBefore(' '),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (bitWidth == w) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Surface(
                        onClick = { haptic.tick(); signedDec = !signedDec },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (signedDec) "SGN" else "UNS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                if (pendingOp != null && pendingOperand != null) {
                    Text(
                        text = "${ProgrammerBaseEngine.formatInBase(pendingOperand!!, activeBase, bitWidth, signedDec)} ${pendingOp!!.symbol} ...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Simultaneous HEX, DEC, OCT, BIN readouts
                NumberBase.entries.forEach { base ->
                    val valStr = ProgrammerBaseEngine.formatInBase(currentValue, base, bitWidth, signedDec)
                    val isSelected = activeBase == base
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.background.copy(alpha = 0.75f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.tick()
                                switchBase(base)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = base.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Text(
                                text = valStr,
                                fontFamily = FontFamily.Monospace,
                                fontSize = if (base == NumberBase.BIN) 12.sp else 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState())
                            )
                            IconButton(
                                onClick = { onCopyValue(valStr.replace(" ", "")) },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy ${base.label}",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val keypadPanel: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = keyColors.keypadSurface,
            modifier = mod
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Bitwise Operators Strip
                Row(
                    modifier = Modifier.fillMaxWidth().weight(0.85f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ProgKey("AND", true, keyColors.operatorContainer, keyColors.operatorContent, Modifier.weight(1f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.AND)
                    }
                    ProgKey("OR", true, keyColors.operatorContainer, keyColors.operatorContent, Modifier.weight(1f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.OR)
                    }
                    ProgKey("XOR", true, keyColors.operatorContainer, keyColors.operatorContent, Modifier.weight(1f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.XOR)
                    }
                    ProgKey("NOT", true, keyColors.operatorContainer, keyColors.operatorContent, Modifier.weight(1f)) {
                        haptic.tick(); applyNot()
                    }
                    ProgKey("NAND", true, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(1f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.NAND)
                    }
                    ProgKey("NOR", true, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(1f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.NOR)
                    }
                    ProgKey("<<", true, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(0.9f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.SHL)
                    }
                    ProgKey(">>", true, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(0.9f)) {
                        haptic.tick(); pushBitwiseOp(BitwiseOp.SHR)
                    }
                }

                // Hex A-F Row + AC / DEL
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf('A', 'B', 'C', 'D', 'E', 'F').forEach { hex ->
                        val enabled = ProgrammerBaseEngine.isDigitValidForBase(hex, activeBase)
                        ProgKey(hex.toString(), enabled, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(1f)) {
                            haptic.tick(); appendDigit(hex)
                        }
                    }
                    ProgKey("⌫", true, keyColors.clearContainer, keyColors.clearContent, Modifier.weight(1f)) {
                        haptic.tick(); backspace()
                    }
                    ProgKey("AC", true, keyColors.clearContainer, keyColors.clearContent, Modifier.weight(1f)) {
                        haptic.tick(isStrong = true); clearAll()
                    }
                }

                // Digits 7..9, 4..6, 1..3, 0, +/-, =
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf('7', '8', '9').forEach { d ->
                        val en = ProgrammerBaseEngine.isDigitValidForBase(d, activeBase)
                        ProgKey(d.toString(), en, keyColors.numeralContainer, keyColors.numeralContent, Modifier.weight(1f)) {
                            haptic.tick(); appendDigit(d)
                        }
                    }
                    listOf('4', '5', '6').forEach { d ->
                        val en = ProgrammerBaseEngine.isDigitValidForBase(d, activeBase)
                        ProgKey(d.toString(), en, keyColors.numeralContainer, keyColors.numeralContent, Modifier.weight(1f)) {
                            haptic.tick(); appendDigit(d)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf('1', '2', '3', '0').forEach { d ->
                        val en = ProgrammerBaseEngine.isDigitValidForBase(d, activeBase)
                        ProgKey(d.toString(), en, keyColors.numeralContainer, keyColors.numeralContent, Modifier.weight(1f)) {
                            haptic.tick(); appendDigit(d)
                        }
                    }
                    ProgKey("+/−", activeBase == NumberBase.DEC, keyColors.utilityContainer, keyColors.utilityContent, Modifier.weight(1f)) {
                        haptic.tick(); toggleSign()
                    }
                    ProgKey("=", true, keyColors.equalsContainer, keyColors.equalsContent, Modifier.weight(1.2f)) {
                        haptic.tick(isStrong = true); evaluatePending()
                    }
                }
            }
        }
    }

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            displayPanel(Modifier.weight(1f).fillMaxHeight())
            keypadPanel(Modifier.weight(1.25f).fillMaxHeight())
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            displayPanel(Modifier.fillMaxWidth())
            keypadPanel(Modifier.fillMaxWidth().weight(1f))
        }
    }
}

@Composable
private fun ProgKey(
    label: String,
    enabled: Boolean,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = bg.copy(alpha = if (enabled) 1f else 0.35f),
        modifier = modifier
            .fillMaxSize()
            .testTag("prog_key_$label")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = if (label.length > 2) 11.sp else 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg.copy(alpha = if (enabled) 1f else 0.35f),
                maxLines = 1
            )
        }
    }
}
