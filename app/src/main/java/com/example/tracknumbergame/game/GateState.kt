package com.example.tracknumbergame.game

data class GateState(
    val rowId: Int,
    val laneIndex: Int,
    val operator: Operator,
    val modifier: Int,
    var y: Float,
    var consumed: Boolean = false
) {
    enum class Operator {
        ADD,
        SUBTRACT,
        MULTIPLY
    }

    val label: String
        get() = when (operator) {
            Operator.ADD -> "+$modifier"
            Operator.SUBTRACT -> "-$modifier"
            Operator.MULTIPLY -> "x$modifier"
        }

    fun applyTo(units: Int): Int = when (operator) {
        Operator.ADD -> units + modifier
        Operator.SUBTRACT -> (units - modifier).coerceAtLeast(1)
        Operator.MULTIPLY -> (units * modifier).coerceAtLeast(1)
    }
}

