package com.example.toolbunch

import kotlin.math.ceil
import kotlin.math.pow

object AppCalculations {
    fun evaluateExpression(expression: String): Double {
        val normalized = expression.replace("×", "x").replace("*", "x").replace(" ", "")
        require(normalized.isNotBlank()) { "Enter an expression" }

        val tokens = tokenize(normalized)
        val output = mutableListOf<Double>()
        val operators = mutableListOf<Char>()

        tokens.forEach { token ->
            when (token) {
                is NumberToken -> output += token.value
                is OperatorToken -> {
                    if (token.operator == '(') {
                        operators += '('
                    } else if (token.operator == ')') {
                        while (operators.isNotEmpty() && operators.last() != '(') {
                            applyOperator(operators.removeAt(operators.lastIndex), output)
                        }
                        require(operators.isNotEmpty()) { "Invalid parentheses" }
                        operators.removeAt(operators.lastIndex)
                    } else {
                        while (operators.isNotEmpty() && operators.last() != '(' &&
                            precedence(operators.last()) >= precedence(token.operator)
                        ) {
                            applyOperator(operators.removeAt(operators.lastIndex), output)
                        }
                        operators += token.operator
                    }
                }
            }
        }

        while (operators.isNotEmpty()) {
            val operator = operators.removeAt(operators.lastIndex)
            require(operator != '(' && operator != ')') { "Invalid parentheses" }
            applyOperator(operator, output)
        }

        require(output.size == 1) { "Invalid expression" }
        val result = output.single()
        require(result.isFinite()) { "Result is out of range" }
        return result
    }

    fun calculateCourtFee(suitValue: Double): Double {
        require(suitValue.isFinite() && suitValue >= 0) { "Suit value must be zero or greater" }
        if (suitValue == 0.0) return 0.0

        var fee = 0.0
        var previousLimit = 0.0
        val tiers = listOf(
            Triple(100.0, 5.0, 0.6),
            Triple(1000.0, 10.0, 1.1),
            Triple(10000.0, 100.0, 7.5),
            Triple(20000.0, 500.0, 30.0),
            Triple(30000.0, 1000.0, 40.0),
            Triple(50000.0, 2000.0, 60.0),
            Triple(100000.0, 4000.0, 80.0),
            Triple(Double.POSITIVE_INFINITY, 10000.0, 100.0)
        )

        for ((limit, interval, rate) in tiers) {
            if (suitValue <= previousLimit) break
            val portion = minOf(suitValue, limit) - previousLimit
            if (portion > 0) fee += ceil(portion / interval) * rate
            if (suitValue <= limit) break
            previousLimit = limit
        }
        return fee
    }

    fun landDetails(acres: Double, guntas: Double): LandDetails {
        require(acres.isFinite() && acres >= 0) { "Acres must be zero or greater" }
        require(guntas.isFinite() && guntas >= 0 && guntas < 40) { "Guntas must be between 0 and 39" }
        val totalGuntas = acres * 40 + guntas
        return LandDetails(totalGuntas / 40.0, totalGuntas % 40.0, totalGuntas)
    }

    fun marketValue(totalGuntas: Double, marketValuePerAcre: Double): Double {
        require(totalGuntas.isFinite() && totalGuntas >= 0) { "Land size must be zero or greater" }
        require(marketValuePerAcre.isFinite() && marketValuePerAcre >= 0) { "Market value must be zero or greater" }
        return totalGuntas * marketValuePerAcre / 40.0
    }

    private fun tokenize(expression: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var index = 0
        while (index < expression.length) {
            val char = expression[index]
            if (char == '(' || char == ')') {
                tokens += OperatorToken(char)
                index++
            } else if (char in "+-x/^%") {
                if (char == '-' && (tokens.isEmpty() ||
                        (tokens.last() is OperatorToken &&
                            (tokens.last() as OperatorToken).operator != ')'))
                ) {
                    index++
                    val start = index
                    var dotCount = 0
                    while (index < expression.length &&
                        (expression[index].isDigit() || expression[index] == '.')) {
                        if (expression[index] == '.') dotCount++
                        index++
                    }
                    require(dotCount <= 1) { "Invalid decimal number" }
                    require(index > start) { "Invalid negative number" }
                    val number = expression.substring(start, index).toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number")
                    tokens += NumberToken(-number)
                } else {
                    tokens += OperatorToken(char)
                    index++
                }
            } else if (char.isDigit() || char == '.') {
                val start = index
                var dotCount = 0
                while (index < expression.length &&
                    (expression[index].isDigit() || expression[index] == '.')) {
                    if (expression[index] == '.') dotCount++
                    index++
                }
                require(dotCount <= 1) { "Invalid decimal number" }
                val number = expression.substring(start, index).toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number")
                tokens += NumberToken(number)
            } else {
                throw IllegalArgumentException("Invalid character: $char")
            }
        }
        require(tokens.isNotEmpty()) { "Enter an expression" }
        return tokens
    }

    private fun applyOperator(operator: Char, output: MutableList<Double>) {
        require(output.size >= 2) { "Invalid expression" }
        val right = output.removeAt(output.lastIndex)
        val left = output.removeAt(output.lastIndex)
        val result = when (operator) {
            '+' -> left + right
            '-' -> left - right
            'x' -> left * right
            '/' -> {
                require(right != 0.0) { "Division by zero" }
                left / right
            }
            '^' -> left.pow(right)
            '%' -> left % right
            else -> throw IllegalArgumentException("Invalid operator: $operator")
        }
        require(result.isFinite()) { "Result is out of range" }
        output += result
    }

    private fun precedence(operator: Char): Int = when (operator) {
        '+', '-' -> 1
        'x', '/', '%' -> 2
        '^' -> 3
        else -> 0
    }

    private sealed interface Token
    private data class NumberToken(val value: Double) : Token
    private data class OperatorToken(val operator: Char) : Token
}

data class LandDetails(
    val totalAcres: Double,
    val remainingGuntas: Double,
    val totalGuntas: Double
)

class Eval {
    fun evaluate(expression: String): Double =
        AppCalculations.evaluateExpression(expression)
}