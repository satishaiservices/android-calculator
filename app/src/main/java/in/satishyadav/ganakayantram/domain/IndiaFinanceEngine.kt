package `in`.satishyadav.ganakayantram.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

data class GstResult(
    val baseAmount: BigDecimal,
    val cgst: BigDecimal,
    val sgst: BigDecimal,
    val igst: BigDecimal,
    val totalAmount: BigDecimal
)

data class EmiResult(
    val monthlyEmi: BigDecimal,
    val totalInterest: BigDecimal,
    val totalPayment: BigDecimal
)

data class DiscountMarginResult(
    val originalPrice: BigDecimal,
    val discountAmount: BigDecimal,
    val finalPrice: BigDecimal,
    val profitAmount: BigDecimal? = null,
    val marginPercent: BigDecimal? = null,
    val markupPercent: BigDecimal? = null
)

object IndiaFinanceEngine {

    private val MC = MathContext(16, RoundingMode.HALF_UP)
    private val HUNDRED = BigDecimal("100")
    private val TWO = BigDecimal("2")

    fun calculateGst(
        amount: BigDecimal,
        ratePercent: Int,
        isAddGst: Boolean
    ): GstResult {
        if (amount <= BigDecimal.ZERO || ratePercent < 0) {
            return GstResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        val rate = BigDecimal(ratePercent)
        val baseAmount: BigDecimal
        val totalAmount: BigDecimal
        val igst: BigDecimal

        if (isAddGst) {
            baseAmount = amount.setScale(2, RoundingMode.HALF_UP)
            igst = amount.multiply(rate, MC).divide(HUNDRED, 2, RoundingMode.HALF_UP)
            totalAmount = baseAmount.add(igst).setScale(2, RoundingMode.HALF_UP)
        } else {
            val divisor = HUNDRED.add(rate)
            baseAmount = amount.multiply(HUNDRED, MC).divide(divisor, 2, RoundingMode.HALF_UP)
            totalAmount = amount.setScale(2, RoundingMode.HALF_UP)
            igst = totalAmount.subtract(baseAmount).setScale(2, RoundingMode.HALF_UP)
        }

        val cgst = igst.divide(TWO, 2, RoundingMode.HALF_UP)
        val sgst = igst.subtract(cgst).setScale(2, RoundingMode.HALF_UP)
        return GstResult(
            baseAmount = baseAmount,
            cgst = cgst,
            sgst = sgst,
            igst = igst,
            totalAmount = totalAmount
        )
    }

    fun calculateEmi(
        principal: BigDecimal,
        annualRatePercent: BigDecimal,
        tenureMonths: Int
    ): EmiResult {
        if (principal <= BigDecimal.ZERO || tenureMonths <= 0 || annualRatePercent < BigDecimal.ZERO) {
            return EmiResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        if (annualRatePercent.compareTo(BigDecimal.ZERO) == 0) {
            val emi = principal.divide(BigDecimal(tenureMonths), 2, RoundingMode.HALF_UP)
            val total = principal.setScale(2, RoundingMode.HALF_UP)
            return EmiResult(emi, BigDecimal.ZERO.setScale(2), total)
        }

        val p = principal.toDouble()
        val monthlyRate = annualRatePercent.toDouble() / 12.0 / 100.0
        val factor = (1.0 + monthlyRate).pow(tenureMonths)
        val emiDouble = p * monthlyRate * factor / (factor - 1.0)
        if (!emiDouble.isFinite()) {
            return EmiResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }

        val emi = BigDecimal(emiDouble, MC).setScale(2, RoundingMode.HALF_UP)
        val totalPayment = emi.multiply(BigDecimal(tenureMonths)).setScale(2, RoundingMode.HALF_UP)
        val totalInterest = totalPayment.subtract(principal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)

        return EmiResult(
            monthlyEmi = emi,
            totalInterest = totalInterest,
            totalPayment = totalPayment
        )
    }

    fun calculateDiscountAndMargin(
        originalPrice: BigDecimal,
        discountPercent: BigDecimal,
        costPrice: BigDecimal? = null
    ): DiscountMarginResult {
        if (originalPrice <= BigDecimal.ZERO) {
            return DiscountMarginResult(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
        }
        val clampedDiscount = discountPercent.coerceIn(BigDecimal.ZERO, HUNDRED)
        val discountAmount = originalPrice.multiply(clampedDiscount, MC)
            .divide(HUNDRED, 2, RoundingMode.HALF_UP)
        val finalPrice = originalPrice.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP)

        if (costPrice != null && costPrice > BigDecimal.ZERO) {
            val profit = finalPrice.subtract(costPrice).setScale(2, RoundingMode.HALF_UP)
            val margin = if (finalPrice.compareTo(BigDecimal.ZERO) > 0) {
                profit.multiply(HUNDRED, MC).divide(finalPrice, 2, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO.setScale(2)
            }
            val markup = profit.multiply(HUNDRED, MC).divide(costPrice, 2, RoundingMode.HALF_UP)
            return DiscountMarginResult(
                originalPrice = originalPrice.setScale(2, RoundingMode.HALF_UP),
                discountAmount = discountAmount,
                finalPrice = finalPrice,
                profitAmount = profit,
                marginPercent = margin,
                markupPercent = markup
            )
        }

        return DiscountMarginResult(
            originalPrice = originalPrice.setScale(2, RoundingMode.HALF_UP),
            discountAmount = discountAmount,
            finalPrice = finalPrice
        )
    }

    fun formatInr(amount: BigDecimal): String {
        val nf = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "₹${nf.format(amount)}"
    }
}
