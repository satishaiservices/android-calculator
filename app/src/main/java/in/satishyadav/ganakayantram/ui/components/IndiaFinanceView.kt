package `in`.satishyadav.ganakayantram.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.satishyadav.ganakayantram.domain.IndiaFinanceEngine
import java.math.BigDecimal

@Composable
fun IndiaFinanceView(
    initialAmount: String?,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("GST (India)") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("EMI / Loan") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Discount & Margin") })
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTab) {
                0 -> GstCalculatorPane(initialAmount, onCopyValue, onSendToCalculator)
                1 -> EmiCalculatorPane(initialAmount, onCopyValue, onSendToCalculator)
                else -> DiscountMarginPane(initialAmount, onCopyValue, onSendToCalculator)
            }
        }
    }
}

@Composable
private fun GstCalculatorPane(
    initialAmount: String?,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (String) -> Unit
) {
    var amountText by remember { mutableStateOf(initialAmount ?: "1000") }
    var gstRate by remember { mutableIntStateOf(18) }
    var isAddGst by remember { mutableStateOf(true) }

    val amount = amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val res = IndiaFinanceEngine.calculateGst(amount, gstRate, isAddGst)

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(if (isAddGst) "Base Amount (₹)" else "Total Inclusive Amount (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isAddGst,
                    onClick = { isAddGst = true },
                    label = { Text("+ Add GST") }
                )
                FilterChip(
                    selected = !isAddGst,
                    onClick = { isAddGst = false },
                    label = { Text("− Remove GST") }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 5, 12, 18, 28).forEach { slab ->
                    FilterChip(
                        selected = gstRate == slab,
                        onClick = { gstRate = slab },
                        label = { Text("${if (isAddGst) "+" else "−"}$slab%", fontSize = 12.sp) }
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FinanceRow("Base Amount", IndiaFinanceEngine.formatInr(res.baseAmount), onCopyValue)
                FinanceRow("CGST (${gstRate / 2.0}%)", IndiaFinanceEngine.formatInr(res.cgst), onCopyValue)
                FinanceRow("SGST (${gstRate / 2.0}%)", IndiaFinanceEngine.formatInr(res.sgst), onCopyValue)
                FinanceRow("Total IGST ($gstRate%)", IndiaFinanceEngine.formatInr(res.igst), onCopyValue)
                HorizontalDivider()
                FinanceRow("Grand Total", IndiaFinanceEngine.formatInr(res.totalAmount), onCopyValue, highlight = true)

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { onSendToCalculator(res.totalAmount.toPlainString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use Total in Calculator")
                }
            }
        }
    }
}

@Composable
private fun EmiCalculatorPane(
    initialAmount: String?,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (String) -> Unit
) {
    var principalText by remember { mutableStateOf(initialAmount ?: "500000") }
    var rateText by remember { mutableStateOf("8.5") }
    var tenureText by remember { mutableStateOf("5") }
    var isYears by remember { mutableStateOf(true) }

    val principal = principalText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rate = rateText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val rawTenure = tenureText.toIntOrNull() ?: 0
    val months = if (isYears) rawTenure * 12 else rawTenure

    val res = IndiaFinanceEngine.calculateEmi(principal, rate, months)

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = principalText,
                onValueChange = { principalText = it },
                label = { Text("Principal Loan Amount (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("Annual Interest (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tenureText,
                    onValueChange = { tenureText = it },
                    label = { Text(if (isYears) "Years" else "Months") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isYears, onClick = { isYears = true }, label = { Text("Years") })
                FilterChip(selected = !isYears, onClick = { isYears = false }, label = { Text("Months") })
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinanceRow("Monthly EMI", IndiaFinanceEngine.formatInr(res.monthlyEmi), onCopyValue, highlight = true)
                FinanceRow("Total Interest", IndiaFinanceEngine.formatInr(res.totalInterest), onCopyValue)
                FinanceRow("Total Payment ($months mo)", IndiaFinanceEngine.formatInr(res.totalPayment), onCopyValue)

                if (res.totalPayment > BigDecimal.ZERO) {
                    val principalShare = (principal.toFloat() / res.totalPayment.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { principalShare },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Text(
                        text = "Principal ${(principalShare * 100).toInt()}% • Interest ${100 - (principalShare * 100).toInt()}%",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = { onSendToCalculator(res.monthlyEmi.toPlainString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use EMI in Calculator")
                }
            }
        }
    }
}

@Composable
private fun DiscountMarginPane(
    initialAmount: String?,
    onCopyValue: (String) -> Unit,
    onSendToCalculator: (String) -> Unit
) {
    var priceText by remember { mutableStateOf(initialAmount ?: "2500") }
    var discountText by remember { mutableStateOf("15") }
    var costText by remember { mutableStateOf("") }

    val orig = priceText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val disc = discountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val cost = costText.toBigDecimalOrNull()

    val res = IndiaFinanceEngine.calculateDiscountAndMargin(orig, disc, cost)

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                label = { Text("Original / MRP Price (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { discountText = it },
                    label = { Text("Discount (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text("Cost Price (Optional ₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FinanceRow("Discount Saved", IndiaFinanceEngine.formatInr(res.discountAmount), onCopyValue)
                FinanceRow("Final Price", IndiaFinanceEngine.formatInr(res.finalPrice), onCopyValue, highlight = true)
                res.profitAmount?.let {
                    HorizontalDivider()
                    FinanceRow("Net Profit", IndiaFinanceEngine.formatInr(it), onCopyValue)
                    FinanceRow("Margin %", "${res.marginPercent}%", onCopyValue)
                    FinanceRow("Markup %", "${res.markupPercent}%", onCopyValue)
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { onSendToCalculator(res.finalPrice.toPlainString()) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use Final Price in Calc")
                }
            }
        }
    }
}

@Composable
private fun FinanceRow(
    label: String,
    value: String,
    onCopy: (String) -> Unit,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCopy(value) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (highlight) 14.sp else 12.sp,
            fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                fontSize = if (highlight) 17.sp else 13.sp,
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
                color = if (highlight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onBackground
            )
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.height(14.dp)
            )
        }
    }
}
