package com.example.prmp_labs.presentation
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CalculatorState(
    val display: String = "0",
    val error: String? = null
)

class CalculatorViewModel : ViewModel() {
    private val _state = MutableStateFlow(CalculatorState())
    val state = _state.asStateFlow()

    fun onNumberClick(number: String) {
        val current = if (_state.value.display == "0") number else _state.value.display + number
        _state.value = _state.value.copy(display = current, error = null)
    }

    fun onClear() {
        _state.value = CalculatorState()
    }
}