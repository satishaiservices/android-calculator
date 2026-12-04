package `in`.satishyadav.ganakayantram.domain

import java.math.BigInteger

enum class NumberBase(val label: String, val radix: Int) {
    DEC("DEC", 10),
    HEX("HEX", 16),
    OCT("OCT", 8),
    BIN("BIN", 2)
}

enum class BitWidth(val label: String, val bits: Int, val mask: Long) {
    QWORD_64("QWORD 64", 64, -1L),
    DWORD_32("DWORD 32", 32, 0xFFFF_FFFFL),
    WORD_16("WORD 16", 16, 0xFFFFL),
    BYTE_8("BYTE 8", 8, 0xFFL)
}

enum class BitwiseOp(val symbol: String) {
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    NAND("NAND"),
    NOR("NOR"),
    SHL("<<"),
    SHR(">>")
}

object ProgrammerBaseEngine {

    fun maskToWidth(value: Long, width: BitWidth): Long = value and width.mask

    fun toSignedInWidth(value: Long, width: BitWidth): Long {
        val masked = maskToWidth(value, width)
        return when (width) {
            BitWidth.QWORD_64 -> masked
            BitWidth.DWORD_32 -> masked.toInt().toLong()
            BitWidth.WORD_16 -> masked.toShort().toLong()
            BitWidth.BYTE_8 -> masked.toByte().toLong()
        }
    }

    fun formatInBase(
        value: Long,
        base: NumberBase,
        width: BitWidth,
        signedDecimal: Boolean = true
    ): String {
        val masked = maskToWidth(value, width)
        return when (base) {
            NumberBase.DEC -> {
                if (signedDecimal) {
                    toSignedInWidth(masked, width).toString()
                } else {
                    java.lang.Long.toUnsignedString(masked)
                }
            }
            NumberBase.HEX -> java.lang.Long.toHexString(masked).uppercase()
            NumberBase.OCT -> java.lang.Long.toOctalString(masked)
            NumberBase.BIN -> {
                val raw = java.lang.Long.toBinaryString(masked)
                // Group into 4-bit nibbles for readability if > 4 bits
                if (raw.length <= 4) raw else raw.reversed().chunked(4).joinToString(" ").reversed()
            }
        }
    }

    fun parseInBase(
        text: String,
        base: NumberBase,
        width: BitWidth
    ): Long? {
        val clean = text.trim().replace(" ", "")
        if (clean.isEmpty() || clean == "-") return 0L
        return try {
            val big = BigInteger(clean, base.radix)
            maskToWidth(big.toLong(), width)
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun isDigitValidForBase(digit: Char, base: NumberBase): Boolean {
        val upper = digit.uppercaseChar()
        return when (base) {
            NumberBase.BIN -> upper == '0' || upper == '1'
            NumberBase.OCT -> upper in '0'..'7'
            NumberBase.DEC -> upper in '0'..'9'
            NumberBase.HEX -> upper in '0'..'9' || upper in 'A'..'F'
        }
    }

    fun applyUnaryNot(value: Long, width: BitWidth): Long =
        maskToWidth(value.inv(), width)

    fun applyBinaryOp(
        left: Long,
        right: Long,
        op: BitwiseOp,
        width: BitWidth,
        signedShift: Boolean = true
    ): Long {
        val a = maskToWidth(left, width)
        val b = maskToWidth(right, width)
        val raw = when (op) {
            BitwiseOp.AND -> a and b
            BitwiseOp.OR -> a or b
            BitwiseOp.XOR -> a xor b
            BitwiseOp.NAND -> (a and b).inv()
            BitwiseOp.NOR -> (a or b).inv()
            BitwiseOp.SHL -> {
                val shift = (b and 0x3FL).toInt().coerceAtMost(width.bits)
                if (shift >= width.bits) 0L else a shl shift
            }
            BitwiseOp.SHR -> {
                val shift = (b and 0x3FL).toInt().coerceAtMost(width.bits)
                if (signedShift) {
                    toSignedInWidth(a, width) shr shift
                } else {
                    a ushr shift
                }
            }
        }
        return maskToWidth(raw, width)
    }
}
