package com.example.basicscodelab

data class CalculatorState(
    val expression: String = "",
    val result: String = "",
    val showScientific: Boolean = false,
    val isRadianMode: Boolean = false
)