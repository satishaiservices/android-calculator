package `in`.satishyadav.ganakayantram.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class ConverterCategory(val label: String) {
    LENGTH("Length"),
    WEIGHT("Weight"),
    TEMPERATURE("Temp"),
    AREA("Area"),
    DATA("Data"),
    BASE("Base")
}

data class UnitDef(
    val id: String,
    val name: String,
    val symbol: String,
    val factorToBase: BigDecimal,
    val note: String? = null
)

object UnitConverterEngine {

    private val MC = MathContext(18, RoundingMode.HALF_UP)

    val lengthUnits: List<UnitDef> = listOf(
        UnitDef("mm", "Millimeter", "mm", BigDecimal("0.001")),
        UnitDef("cm", "Centimeter", "cm", BigDecimal("0.01")),
        UnitDef("m", "Meter", "m", BigDecimal("1")),
        UnitDef("km", "Kilometer", "km", BigDecimal("1000")),
        UnitDef("in", "Inch", "in", BigDecimal("0.0254")),
        UnitDef("ft", "Foot", "ft", BigDecimal("0.3048")),
        UnitDef("yd", "Yard", "yd", BigDecimal("0.9144")),
        UnitDef("mi", "Mile", "mi", BigDecimal("1609.344")),
        UnitDef("nmi", "Nautical Mile", "nmi", BigDecimal("1852")),
        UnitDef("um", "Micron", "µm", BigDecimal("0.000001"))
    )

    val weightUnits: List<UnitDef> = listOf(
        UnitDef("mg", "Milligram", "mg", BigDecimal("0.001")),
        UnitDef("g", "Gram", "g", BigDecimal("1")),
        UnitDef("kg", "Kilogram", "kg", BigDecimal("1000")),
        UnitDef("t", "Metric Ton", "t", BigDecimal("1000000")),
        UnitDef("oz", "Ounce", "oz", BigDecimal("28.349523125")),
        UnitDef("lb", "Pound", "lb", BigDecimal("453.59237")),
        UnitDef("st", "Stone", "st", BigDecimal("6350.29318")),
        UnitDef("ct", "Carat", "ct", BigDecimal("0.2")),
        UnitDef("tola", "Tola (India)", "tola", BigDecimal("11.6638"), note = "11.6638 g")
    )

    val temperatureUnits: List<UnitDef> = listOf(
        UnitDef("C", "Celsius", "°C", BigDecimal.ONE),
        UnitDef("F", "Fahrenheit", "°F", BigDecimal.ONE),
        UnitDef("K", "Kelvin", "K", BigDecimal.ONE)
    )

    val areaUnits: List<UnitDef> = listOf(
        UnitDef("sqmm", "Sq Millimeter", "mm²", BigDecimal("0.000001")),
        UnitDef("sqcm", "Sq Centimeter", "cm²", BigDecimal("0.0001")),
        UnitDef("sqm", "Sq Meter", "m²", BigDecimal("1")),
        UnitDef("sqkm", "Sq Kilometer", "km²", BigDecimal("1000000")),
        UnitDef("sqin", "Sq Inch", "in²", BigDecimal("0.00064516")),
        UnitDef("sqft", "Sq Foot", "ft²", BigDecimal("0.09290304")),
        UnitDef("sqyd", "Sq Yard", "yd²", BigDecimal("0.83612736")),
        UnitDef("acre", "Acre", "ac", BigDecimal("4046.8564224")),
        UnitDef("ha", "Hectare", "ha", BigDecimal("10000")),
        UnitDef("gaj", "Gaj (India)", "gaj", BigDecimal("0.83612736"), note = "1 Gaj = 1 sq yd = 9 sq ft"),
        UnitDef("bigha", "Bigha (Pucca, North India)", "bigha", BigDecimal("2529.285264"), note = "Standard 3,025 sq yd (UP/North India)")
    )

    fun dataUnits(useIec1024: Boolean): List<UnitDef> {
        val step = if (useIec1024) BigDecimal("1024") else BigDecimal("1000")
        val byteBase = BigDecimal("8") // Base unit is Bit
        val kb = byteBase.multiply(step)
        val mb = kb.multiply(step)
        val gb = mb.multiply(step)
        val tb = gb.multiply(step)
        val pb = tb.multiply(step)
        val suffix = if (useIec1024) " (1024)" else " (1000)"
        return listOf(
            UnitDef("bit", "Bit", "b", BigDecimal.ONE),
            UnitDef("byte", "Byte", "B", byteBase),
            UnitDef("kb", if (useIec1024) "Kibibyte / KB" else "Kilobyte", if (useIec1024) "KiB" else "KB", kb, note = "1024^1 / 1000^1$suffix"),
            UnitDef("mb", if (useIec1024) "Mebibyte / MB" else "Megabyte", if (useIec1024) "MiB" else "MB", mb),
            UnitDef("gb", if (useIec1024) "Gibibyte / GB" else "Gigabyte", if (useIec1024) "GiB" else "GB", gb),
            UnitDef("tb", if (useIec1024) "Tebibyte / TB" else "Terabyte", if (useIec1024) "TiB" else "TB", tb),
            UnitDef("pb", if (useIec1024) "Pebibyte / PB" else "Petabyte", if (useIec1024) "PiB" else "PB", pb)
        )
    }

    fun unitsFor(category: ConverterCategory, useIec1024: Boolean = false): List<UnitDef> = when (category) {
        ConverterCategory.LENGTH -> lengthUnits
        ConverterCategory.WEIGHT -> weightUnits
        ConverterCategory.TEMPERATURE -> temperatureUnits
        ConverterCategory.AREA -> areaUnits
        ConverterCategory.DATA -> dataUnits(useIec1024)
        ConverterCategory.BASE -> emptyList()
    }

    fun convert(
        value: BigDecimal,
        from: UnitDef,
        to: UnitDef,
        category: ConverterCategory
    ): BigDecimal {
        if (from.id == to.id) return value
        if (category == ConverterCategory.TEMPERATURE) {
            return convertTemperature(value, from.id, to.id)
        }
        val inBase = value.multiply(from.factorToBase, MC)
        return inBase.divide(to.factorToBase, MC)
    }

    fun convertToAll(
        value: BigDecimal,
        from: UnitDef,
        category: ConverterCategory,
        useIec1024: Boolean = false
    ): List<Pair<UnitDef, String>> {
        val list = unitsFor(category, useIec1024)
        return list.map { target ->
            val converted = convert(value, from, target, category)
            target to formatConverted(converted)
        }
    }

    private fun convertTemperature(value: BigDecimal, fromId: String, toId: String): BigDecimal {
        val nine = BigDecimal("9")
        val five = BigDecimal("5")
        val thirtyTwo = BigDecimal("32")
        val kelvinOffset = BigDecimal("273.15")

        val celsius = when (fromId) {
            "C" -> value
            "F" -> value.subtract(thirtyTwo).multiply(five, MC).divide(nine, MC)
            "K" -> value.subtract(kelvinOffset)
            else -> value
        }

        return when (toId) {
            "C" -> celsius
            "F" -> celsius.multiply(nine, MC).divide(five, MC).add(thirtyTwo)
            "K" -> celsius.add(kelvinOffset)
            else -> celsius
        }
    }

    fun formatConverted(value: BigDecimal): String {
        val rounded = value.round(MathContext(12, RoundingMode.HALF_UP))
        val clean = if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded.stripTrailingZeros()
        val absVal = clean.abs()
        val plain = clean.toPlainString()
        return if (clean.compareTo(BigDecimal.ZERO) != 0 &&
            (plain.length > 15 || absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-7"))
        ) {
            clean.round(MathContext(9, RoundingMode.HALF_UP)).stripTrailingZeros().toString()
        } else {
            plain
        }
    }
}
