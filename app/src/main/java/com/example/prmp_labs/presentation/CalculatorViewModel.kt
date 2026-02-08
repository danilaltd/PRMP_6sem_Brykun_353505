package com.example.prmp_labs.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class CalculatorState(
    val display: String = "0",
    val error: String? = null
)

class CalculatorViewModel : ViewModel() {
    private val _state = MutableStateFlow(CalculatorState())
    val state = _state.asStateFlow()

    // Internal fields
    private var operand: BigDecimal? = null           // left operand
    private var pendingOp: String? = null            // "+", "-", "*", "/"
    private var isNewInput: Boolean = true          // next number replaces display
    private val mc = MathContext(16, RoundingMode.HALF_UP) // precision

    // Max length of displayed digits (excluding decimal point and minus)
    private val MAX_DIGITS = 20

    fun onNumberClick(number: String) {
        if (_state.value.error != null) {
            // if previously error, reset first
            resetAll()
        }
        val cur = _state.value.display
        val newDisplay = when {
            isNewInput -> {
                isNewInput = false
                // avoid leading zeros
                if (number == "0") "0" else number
            }
            cur == "0" && !cur.contains(".") -> {
                // replace leading zero
                number
            }
            else -> {
                // append but respect max digits
                val digitsOnly = cur.replace("-", "").replace(".", "")
                if (digitsOnly.length >= MAX_DIGITS) cur else cur + number
            }
        }
        _state.value = _state.value.copy(display = newDisplay, error = null)
    }

    fun onClear() {
        resetAll()
        _state.value = CalculatorState()
    }

    fun onBackspace() {
        if (_state.value.error != null) {
            // clear error like a clear
            onClear()
            return
        }
        val cur = _state.value.display
        if (isNewInput) {
            // if flag set, treat backspace as clearing to 0
            _state.value = _state.value.copy(display = "0", error = null)
            isNewInput = true
            return
        }
        if (cur.length <= 1 || (cur.length == 2 && cur.startsWith("-"))) {
            _state.value = _state.value.copy(display = "0", error = null)
        } else {
            val newDisplay = cur.dropLast(1)
            // if only "-" remains, convert to 0
            if (newDisplay == "-" || newDisplay.isEmpty()) {
                _state.value = _state.value.copy(display = "0", error = null)
            } else {
                _state.value = _state.value.copy(display = newDisplay, error = null)
            }
        }
    }

    fun onPercent() {
        if (_state.value.error != null) return
        try {
            val current = parseDisplay()
            val result = if (operand != null && (pendingOp == "+" || pendingOp == "-")) {
                // percent relative to left operand: e.g. a + b% -> b% = a * b / 100
                operand!!.multiply(current, mc).divide(BigDecimal(100), mc)
            } else {
                // simple percent: divide current by 100
                current.divide(BigDecimal(100), mc)
            }
            _state.value = _state.value.copy(display = formatResult(result), error = null)
            // after percent, treat it as typed number (so user can press = or operator)
            isNewInput = true
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = "Error")
        }
    }

    fun onComma() {
        if (_state.value.error != null) {
            resetAll()
        }
        var cur = _state.value.display
        if (isNewInput) {
            // start new number "0."
            cur = "0."
            isNewInput = false
            _state.value = _state.value.copy(display = cur, error = null)
            return
        }
        if (!cur.contains(".")) {
            // allow adding decimal if not present
            _state.value = _state.value.copy(display = cur + ".", error = null)
        }
    }

    // Equals button - apply pending operation (if any)
    fun onEquals() {
        if (_state.value.error != null) return
        if (pendingOp == null) {
            // nothing to do
            return
        }
        try {
            val current = parseDisplay()
            val result = applyOperation(operand, current, pendingOp!!)
            operand = result
            pendingOp = null
            _state.value = _state.value.copy(display = formatResult(result), error = null)
            isNewInput = true
        } catch (e: ArithmeticException) {
            _state.value = _state.value.copy(error = "Division by zero", display = "Error")
            // keep operand/pendingOp as-is or reset
            operand = null
            pendingOp = null
            isNewInput = true
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = "Error", display = "Error")
            operand = null
            pendingOp = null
            isNewInput = true
        }
    }

    fun onOperator(op: String) {
        if (_state.value.error != null) return
        try {
            val current = parseDisplay()
            if (operand == null) {
                // first operator: store current as operand
                operand = current
            } else {
                // there's a pending operand and maybe a pending operator -> compute
                if (pendingOp != null) {
                    val result = applyOperation(operand, current, pendingOp!!)
                    operand = result
                    _state.value = _state.value.copy(display = formatResult(result), error = null)
                } else {
                    // no pending op (shouldn't happen often), set operand to current
                    operand = current
                }
            }
            // set new pending operator
            pendingOp = op
            isNewInput = true
        } catch (e: ArithmeticException) {
            _state.value = _state.value.copy(error = "Division by zero", display = "Error")
            resetPending()
        } catch (e: Exception) {
            _state.value = _state.value.copy(error = "Error", display = "Error")
            resetPending()
        }
    }

    fun onToggleSign() {
        if (_state.value.error != null) return

        val cur = _state.value.display

        if (isNewInput) {
            val newDisplay = if (cur.startsWith("-")) cur.removePrefix("-") else "-$cur"
            _state.value = _state.value.copy(display = newDisplay, error = null)
            isNewInput = false
            return
        }

        val toggled = if (cur.startsWith("-")) cur.removePrefix("-") else "-$cur"
        _state.value = _state.value.copy(display = toggled, error = null)
    }


    // parse current display to BigDecimal
    private fun parseDisplay(): BigDecimal {
        val text = _state.value.display.replace(',', '.') // just in case UI uses comma
        // BigDecimal constructor handles normal decimal strings and leading minus
        return try {
            BigDecimal(text, mc)
        } catch (e: Exception) {
            // fallback to 0
            BigDecimal.ZERO
        }
    }

    // apply a single binary operation (left op right)
    @Throws(ArithmeticException::class)
    private fun applyOperation(left: BigDecimal?, right: BigDecimal, op: String): BigDecimal {
        val a = left ?: BigDecimal.ZERO
        return when (op) {
            "+" -> a.add(right, mc)
            "-" -> a.subtract(right, mc)
            "*" -> a.multiply(right, mc)
            "/" -> {
                if (right.compareTo(BigDecimal.ZERO) == 0) {
                    throw ArithmeticException("Division by zero")
                }
                // divide with scale/rounding
                a.divide(right, mc)
            }
            else -> right
        }
    }

    // Format result to string for display: remove trailing zeros, avoid scientific notation
    private fun formatResult(value: BigDecimal): String {
        // Normalize to avoid trailing zeros; use plain string
        var v = value.stripTrailingZeros()
        // If it's an integer value, show without decimal point
        return try {
            // For very small/large numbers, toPlainString can be long; cap length if necessary
            var s = v.toPlainString()
            // Replace "-0" with "0"
            if (s == "-0" || s == "-0.0") s = "0"
            // Limit length of integer part
            if (!s.contains(".") && s.length > MAX_DIGITS) {
                // switch to scientific-like trimmed representation
                s = v.round(mc).toEngineeringString()
            }
            s
        } catch (e: Exception) {
            // fallback
            value.toString()
        }
    }

    private fun resetAll() {
        operand = null
        pendingOp = null
        isNewInput = true
    }

    private fun resetPending() {
        operand = null
        pendingOp = null
        isNewInput = true
    }
}
