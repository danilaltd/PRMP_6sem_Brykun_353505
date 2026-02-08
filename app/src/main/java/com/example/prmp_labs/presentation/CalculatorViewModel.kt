package com.example.prmp_labs.presentation

import androidx.lifecycle.ViewModel
import com.example.prmp_labs.domain.CalculatorEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CalculatorState(
    val display: String = "0",
    val error: String? = null
)

class CalculatorViewModel : ViewModel() {

    private val engine = CalculatorEngine()

    private val _state = MutableStateFlow(CalculatorState())
    val state = _state.asStateFlow()

    fun onNumberClick(number: String) =
        update { engine.inputNumber(it.display, number).first }

    fun onBackspace() =
        update { engine.backspace(it.display) }

    fun onToggleSign() =
        update { engine.toggleSign(it.display) }

    fun onComma() =
        update { engine.addComma(it.display) }

    fun onPercent() =
        safeUpdate { engine.percent(it.display) }

    fun onOperator(op: String) =
        safeUpdate { engine.operator(it.display, op) }

    fun onEquals() =
        safeUpdate { engine.equals(it.display) }

    fun onClear() {
        engine.clear()
        _state.value = CalculatorState()
    }

    // -------- helpers --------

    private fun update(transform: (CalculatorState) -> String) {
        val newDisplay = transform(_state.value)
        _state.value = _state.value.copy(display = newDisplay, error = null)
    }

    private fun safeUpdate(transform: (CalculatorState) -> String) {
        try {
            update(transform)
        } catch (e: ArithmeticException) {
            _state.value = CalculatorState(display = "Error", error = e.message)
            engine.clear()
        }
    }
}
