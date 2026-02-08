package com.example.prmp_labs.domain

sealed interface Operation {
    object Add : Operation
    object Subtract : Operation
    object Multiply : Operation
    object Divide : Operation
    object None : Operation
}

object CalculatorInteractor {
    fun calculate(a: Double, b: Double, op: Operation): Result<Double> {
        return when (op) {
            is Operation.Add -> Result.success(a + b)
            is Operation.Subtract -> Result.success(a - b)
            is Operation.Multiply -> Result.success(a * b)
            is Operation.Divide -> {
                if (b == 0.0) Result.failure(ArithmeticException("Division by zero"))
                else Result.success(a / b)
            }
            is Operation.None -> Result.success(a)
        }
    }
}