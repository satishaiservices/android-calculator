package `in`.satishyadav.ganakayantram.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ConverterAndBaseTest {

    @Test
    fun lengthAndWeightConversions_includingTola_areExact() {
        val inch = UnitConverterEngine.lengthUnits.first { it.id == "in" }
        val cm = UnitConverterEngine.lengthUnits.first { it.id == "cm" }
        val cmVal = UnitConverterEngine.convert(BigDecimal("1"), inch, cm, ConverterCategory.LENGTH)
        assertEquals("2.54", UnitConverterEngine.formatConverted(cmVal))

        val tola = UnitConverterEngine.weightUnits.first { it.id == "tola" }
        val gram = UnitConverterEngine.weightUnits.first { it.id == "g" }
        val gramVal = UnitConverterEngine.convert(BigDecimal("1"), tola, gram, ConverterCategory.WEIGHT)
        assertEquals("11.6638", UnitConverterEngine.formatConverted(gramVal))
    }

    @Test
    fun temperatureConversions_handleCelsiusFahrenheitKelvin() {
        val c = UnitConverterEngine.temperatureUnits.first { it.id == "C" }
        val f = UnitConverterEngine.temperatureUnits.first { it.id == "F" }
        val k = UnitConverterEngine.temperatureUnits.first { it.id == "K" }

        assertEquals(
            "212",
            UnitConverterEngine.formatConverted(UnitConverterEngine.convert(BigDecimal("100"), c, f, ConverterCategory.TEMPERATURE))
        )
        assertEquals(
            "-40",
            UnitConverterEngine.formatConverted(UnitConverterEngine.convert(BigDecimal("-40"), c, f, ConverterCategory.TEMPERATURE))
        )
        assertEquals(
            "273.15",
            UnitConverterEngine.formatConverted(UnitConverterEngine.convert(BigDecimal("0"), c, k, ConverterCategory.TEMPERATURE))
        )
    }

    @Test
    fun areaIndianUnitsAndDataSiVsIec_convertProperly() {
        val bigha = UnitConverterEngine.areaUnits.first { it.id == "bigha" }
        val gaj = UnitConverterEngine.areaUnits.first { it.id == "gaj" }
        val gajPerBigha = UnitConverterEngine.convert(BigDecimal("1"), bigha, gaj, ConverterCategory.AREA)
        assertEquals("3025", UnitConverterEngine.formatConverted(gajPerBigha))

        val iecUnits = UnitConverterEngine.dataUnits(useIec1024 = true)
        val siUnits = UnitConverterEngine.dataUnits(useIec1024 = false)
        val iecKb = iecUnits.first { it.id == "kb" }
        val iecByte = iecUnits.first { it.id == "byte" }
        assertEquals("1024", UnitConverterEngine.formatConverted(UnitConverterEngine.convert(BigDecimal("1"), iecKb, iecByte, ConverterCategory.DATA)))

        val siKb = siUnits.first { it.id == "kb" }
        val siByte = siUnits.first { it.id == "byte" }
        assertEquals("1000", UnitConverterEngine.formatConverted(UnitConverterEngine.convert(BigDecimal("1"), siKb, siByte, ConverterCategory.DATA)))
    }

    @Test
    fun programmerBaseEngine_handlesMultiBaseBitWidthsAndBitwiseOps() {
        assertEquals("FF", ProgrammerBaseEngine.formatInBase(255L, NumberBase.HEX, BitWidth.BYTE_8))
        assertEquals("377", ProgrammerBaseEngine.formatInBase(255L, NumberBase.OCT, BitWidth.BYTE_8))
        assertEquals("1111 1111", ProgrammerBaseEngine.formatInBase(255L, NumberBase.BIN, BitWidth.BYTE_8))
        assertEquals("-1", ProgrammerBaseEngine.formatInBase(255L, NumberBase.DEC, BitWidth.BYTE_8, signedDecimal = true))
        assertEquals("255", ProgrammerBaseEngine.formatInBase(255L, NumberBase.DEC, BitWidth.BYTE_8, signedDecimal = false))

        assertEquals(0xF0L, ProgrammerBaseEngine.applyUnaryNot(0x0FL, BitWidth.BYTE_8))
        assertEquals(0x0AL, ProgrammerBaseEngine.applyBinaryOp(0x0EL, 0x0BL, BitwiseOp.AND, BitWidth.BYTE_8))
        assertEquals(0x0FL, ProgrammerBaseEngine.applyBinaryOp(0x0AL, 0x05L, BitwiseOp.OR, BitWidth.BYTE_8))
        assertEquals(0x06L, ProgrammerBaseEngine.applyBinaryOp(0x0AL, 0x0CL, BitwiseOp.XOR, BitWidth.BYTE_8))
        assertEquals(0xF5L, ProgrammerBaseEngine.applyBinaryOp(0x0EL, 0x0BL, BitwiseOp.NAND, BitWidth.BYTE_8))
        assertEquals(0xF0L, ProgrammerBaseEngine.applyBinaryOp(0x0AL, 0x05L, BitwiseOp.NOR, BitWidth.BYTE_8))
        assertEquals(16L, ProgrammerBaseEngine.applyBinaryOp(2L, 3L, BitwiseOp.SHL, BitWidth.BYTE_8))
        assertEquals(4L, ProgrammerBaseEngine.applyBinaryOp(16L, 2L, BitwiseOp.SHR, BitWidth.BYTE_8))

        assertTrue(ProgrammerBaseEngine.isDigitValidForBase('F', NumberBase.HEX))
        assertFalse(ProgrammerBaseEngine.isDigitValidForBase('8', NumberBase.OCT))
        assertFalse(ProgrammerBaseEngine.isDigitValidForBase('2', NumberBase.BIN))
    }
}
