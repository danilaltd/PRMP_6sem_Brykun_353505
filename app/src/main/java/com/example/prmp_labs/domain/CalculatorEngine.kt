package com.example.prmp_labs.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class CalculatorEngine {

    private var operand: BigDecimal? = null
    private var pendingOp: String? = null
    private var isNewInput: Boolean = true

    private val mc = MathContext(16, RoundingMode.HALF_UP)
    private val MAX_DIGITS = 20

    fun inputNumber(display: String, number: String): Pair<String, Boolean> {
        val newDisplay = when {
            isNewInput -> {
                isNewInput = false
                if (number == "0") "0" else number
            }
            display == "0" && !display.contains(".") -> number
            else -> {
                val digitsOnly = display.replace("-", "").replace(".", "")
                if (digitsOnly.length >= MAX_DIGITS) display else display + number
            }
        }
        return newDisplay to false
    }

    fun backspace(display: String): String {
        if (isNewInput) return "0"

        return when {
            display.length <= 1 || (display.length == 2 && display.startsWith("-")) -> "0"
            display.dropLast(1) == "-" -> "0"
            else -> display.dropLast(1)
        }
    }

    fun toggleSign(display: String): String {
        isNewInput = false
        return if (display != "0"){
             if (display.startsWith("-")) {
                display.removePrefix("-")
            } else {
                "-$display"
            }
        } else {
            display
        }
    }

    fun addComma(display: String): String {
        if (isNewInput) {
            isNewInput = false
            return "0."
        }
        return if (display.contains(".")) display else "$display."
    }

    fun percent(display: String): String {
        val current = parse(display)
        val result = if (operand != null && (pendingOp == "+" || pendingOp == "-")) {
            operand!!.multiply(current, mc).divide(BigDecimal(100), mc)
        } else {
            current.divide(BigDecimal(100), mc)
        }
        isNewInput = true
        return format(result)
    }

    fun operator(display: String, op: String): String {
        val current = parse(display)
        operand = if (operand == null) {
            current
        } else if (pendingOp != null) {
            apply(operand!!, current, pendingOp!!)
        } else {
            current
        }
        pendingOp = op
        isNewInput = true
        return format(operand!!)
    }

    fun equals(display: String): CalculationResult {
        if (pendingOp == null) return CalculationResult(display)

        val left = operand ?: BigDecimal.ZERO
        val right = parse(display)
        val op = pendingOp!!

        val result = apply(left, right, op)

        val historyItem = HistoryItem(
            expression = "${format(left)} $op ${format(right)}",
            result = format(result)
        )

        operand = result
        pendingOp = null
        isNewInput = true

        return CalculationResult(format(result), historyItem)
    }
    fun clear() {
        operand = null
        pendingOp = null
        isNewInput = true
    }

    private fun parse(text: String): BigDecimal =
        try {
            BigDecimal(text.replace(',', '.'), mc)
        } catch (_: Exception) {
            BigDecimal.ZERO
        }

    private fun apply(a: BigDecimal, b: BigDecimal, op: String): BigDecimal =
        when (op) {
            "+" -> a.add(b, mc)
            "-" -> a.subtract(b, mc)
            "*" -> a.multiply(b, mc)
            "/" -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) {
                    throw ArithmeticException("Division by zero")
                }
                a.divide(b, mc)
            }
            else -> b
        }

    private fun format(value: BigDecimal): String {
        val v = value.stripTrailingZeros()
        var s = v.toPlainString()
        if (s == "-0" || s == "-0.0") s = "0"
        return s
    }
}
