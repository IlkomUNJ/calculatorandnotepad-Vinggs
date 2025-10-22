package com.example.basicscodelab

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorState())
    val uiState: StateFlow<CalculatorState> = _uiState.asStateFlow()

    fun onInput(input: String) {
        _uiState.update { currentState ->
            if (input == "PI") {
                currentState.copy(expression = currentState.expression + "π")
            } else {
                currentState.copy(expression = currentState.expression + input)
            }
        }
    }

    fun onClear() {
        _uiState.update {
            it.copy(expression = "", result = "")
        }
    }

    fun onDelete() {
        _uiState.update { currentState ->
            if (currentState.expression.isNotEmpty()) {
                currentState.copy(expression = currentState.expression.dropLast(1))
            } else {
                currentState
            }
        }
    }

    fun onCalculate() {
        _uiState.update { currentState ->
            val calcResult = CalculatorLogic.evaluateExpression(
                currentState.expression,
                currentState.isRadianMode
            )

            if (calcResult != "Error") {
                currentState.copy(result = calcResult, expression = calcResult)
            } else {
                currentState.copy(result = calcResult)
            }
        }
    }

    fun onToggleScientific() {
        _uiState.update {
            it.copy(showScientific = !it.showScientific)
        }
    }

    fun onToggleMode() {
        _uiState.update {
            it.copy(isRadianMode = !it.isRadianMode)
        }
    }
}