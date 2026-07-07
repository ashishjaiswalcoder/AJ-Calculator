package com.example

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.floor

// --- Advanced Math Evaluator ---
class MathParser(private val str: String) {
    private var pos = -1
    private var ch = 0

    private fun nextChar() {
        ch = if (++pos < str.length) str[pos].code else -1
    }

    private fun eat(charToEat: Int): Boolean {
        while (ch == ' '.code) nextChar()
        if (ch == charToEat) {
            nextChar()
            return true
        }
        return false
    }

    fun parse(): Double {
        nextChar()
        val x = parseExpression()
        if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
        return x
    }

    // expression = term | expression `+` term | expression `-` term
    private fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            if (eat('+'.code)) x += parseTerm()
            else if (eat('-'.code)) x -= parseTerm()
            else break
        }
        return x
    }

    // term = factor | term `×` factor | term `÷` factor
    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            if (eat('×'.code) || eat('*'.code)) {
                x *= parseFactor()
            } else if (eat('÷'.code) || eat('/'.code)) {
                val divisor = parseFactor()
                if (divisor == 0.0) throw ArithmeticException("Division by zero")
                x /= divisor
            } else {
                break
            }
        }
        return x
    }

    // factor = `+` factor | `-` factor | `(` expression `)` | number | function factor | factor `^` factor
    private fun parseFactor(): Double {
        if (eat('+'.code)) return parseFactor()
        if (eat('-'.code)) return -parseFactor()

        var x: Double
        val startPos = this.pos
        if (eat('('.code)) {
            x = parseExpression()
            eat(')'.code)
        } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) {
            while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
            x = str.substring(startPos, this.pos).toDouble()
        } else if ((ch >= 'a'.code && ch <= 'z'.code) || ch == 'π'.code || ch == 'e'.code || ch == '√'.code) {
            if (eat('π'.code)) {
                x = Math.PI
            } else if (eat('e'.code)) {
                x = Math.E
            } else if (eat('√'.code)) {
                x = parseFactor()
                if (x < 0.0) throw ArithmeticException("Square root of negative number")
                x = Math.sqrt(x)
            } else {
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = str.substring(startPos, this.pos)
                x = parseFactor()
                x = when (func) {
                    "sin" -> Math.sin(Math.toRadians(x))
                    "cos" -> Math.cos(Math.toRadians(x))
                    "tan" -> Math.tan(Math.toRadians(x))
                    "log" -> Math.log10(x)
                    "ln" -> Math.log(x)
                    "sqrt" -> {
                        if (x < 0.0) throw ArithmeticException("Square root of negative number")
                        Math.sqrt(x)
                    }
                    else -> throw RuntimeException("Unknown function: $func")
                }
            }
        } else {
            throw RuntimeException("Unexpected character: " + ch.toChar())
        }

        if (eat('^'.code)) {
            x = Math.pow(x, parseFactor())
        }

        return x
    }
}

// --- Calculator ViewModel ---
class CalculatorViewModel(
    private val repository: CalculatorRepository,
    private val context: Context
) : ViewModel() {

    // Mathematical formula expression, e.g. "5 + 3 × sin(30)"
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    // History expression line above the current active expression, e.g. "5+5"
    private val _historyExpression = MutableStateFlow("")
    val historyExpression: StateFlow<String> = _historyExpression.asStateFlow()

    // Current display output, e.g. "8.6"
    private val _displayResult = MutableStateFlow("")
    val displayResult: StateFlow<String> = _displayResult.asStateFlow()

    // Active memory buffer
    private val _memoryValue = MutableStateFlow(0.0)
    val memoryValue: StateFlow<Double> = _memoryValue.asStateFlow()

    // App theme customization states
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Room persistence history stream
    val historyList = repository.allHistory

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    /**
     * Handles physical and visual keyboard calculator key clicks.
     */
    fun onButtonClick(label: String) {
        // Haptic feedback enabled by default and triggered on every button click
        Utils.triggerHapticFeedback(context)

        when (label) {
            "AC" -> {
                _expression.value = ""
                _historyExpression.value = ""
                _displayResult.value = ""
            }
            "C" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    _expression.value = current.dropLast(1)
                }
                if (_expression.value.isEmpty()) {
                    _historyExpression.value = ""
                    _displayResult.value = ""
                } else {
                    evaluateRunning()
                }
            }
            "=", "+", "−", "×", "÷" -> {
                val expr = _expression.value
                val currentResult = _displayResult.value
                
                // Roll up current expression to history if we have an active preview result
                val hasOperator = expr.any { it == '+' || it == '−' || it == '×' || it == '÷' }
                if (hasOperator && currentResult.isNotEmpty() && currentResult != "Error") {
                    _historyExpression.value = expr
                    if (label == "=") {
                        _expression.value = currentResult
                        _displayResult.value = ""
                        // Save to Room DB
                        viewModelScope.launch {
                            repository.insert(expr, currentResult)
                        }
                    } else {
                        _expression.value = currentResult + label
                        _displayResult.value = ""
                    }
                } else {
                    if (label != "=") {
                        _expression.value += label
                    }
                }
                evaluateRunning()
            }
            "%" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    _expression.value = "$current×0.01"
                    evaluateRunning()
                }
            }
            "+/-" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    // Quick negative prefix toggle supporting both minus symbols
                    if ((current.startsWith("-(") || current.startsWith("−(")) && current.endsWith(")")) {
                        _expression.value = current.substring(2, current.length - 1)
                    } else {
                        _expression.value = "−($current)"
                    }
                    evaluateRunning()
                }
            }
            "sin", "cos", "tan", "log", "ln" -> {
                _expression.value += "$label("
            }
            "x²" -> {
                _expression.value += "^2"
                evaluateRunning()
            }
            "x^y" -> {
                _expression.value += "^"
            }
            "√" -> {
                _expression.value += "√("
            }
            "π", "e" -> {
                _expression.value += label
                evaluateRunning()
            }
            // Memory operations
            "MC" -> {
                _memoryValue.value = 0.0
            }
            "MR" -> {
                val mem = formatResult(_memoryValue.value)
                _expression.value += mem
                evaluateRunning()
            }
            "M+" -> {
                try {
                    val currentDisplay = _displayResult.value
                    if (currentDisplay != "Error" && currentDisplay != "0" && currentDisplay.isNotEmpty()) {
                        _memoryValue.value += currentDisplay.toDouble()
                    }
                } catch (e: Exception) {
                    // Ignore memory parsing errors
                }
            }
            "M-" -> {
                try {
                    val currentDisplay = _displayResult.value
                    if (currentDisplay != "Error" && currentDisplay != "0" && currentDisplay.isNotEmpty()) {
                        _memoryValue.value -= currentDisplay.toDouble()
                    }
                } catch (e: Exception) {
                    // Ignore memory parsing errors
                }
            }
            else -> {
                // For direct numbers and basic operators (+, -, ×, ÷)
                _expression.value += label
                evaluateRunning()
            }
        }
    }

    private fun evaluateRunning() {
        val expr = _expression.value
        if (expr.isEmpty()) {
            _displayResult.value = ""
            return
        }

        // Only show preview if the expression actually contains an operator
        val hasOperator = expr.any { it == '+' || it == '−' || it == '×' || it == '÷' }
        if (!hasOperator) {
            _displayResult.value = ""
            return
        }

        try {
            val parsedExpr = sanitizeExpression(expr)
            val resultValue = MathParser(parsedExpr).parse()
            _displayResult.value = formatResult(resultValue)
        } catch (e: Exception) {
            // Keep preview empty or clear it on incomplete operator
            _displayResult.value = ""
        }
    }

    private fun sanitizeExpression(expr: String): String {
        var formatted = expr
            .replace("÷", "/")
            .replace("×", "*")
            .replace("−", "-")
        
        // Auto-close open brackets
        val openCount = formatted.count { it == '(' }
        val closeCount = formatted.count { it == ')' }
        if (openCount > closeCount) {
            formatted += ")".repeat(openCount - closeCount)
        }
        return formatted
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Error"
        
        // Handle integers gracefully (remove .0)
        return if (value == floor(value)) {
            value.toLong().toString()
        } else {
            // Limit decimal places to 8
            val formatted = String.format("%.8f", value).trimEnd('0')
            if (formatted.endsWith(".")) formatted.dropLast(1) else formatted
        }
    }

    /**
     * Clear all calculation histories from the Room database.
     */
    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    /**
     * Select a specific history item to populate back to the calculation bar.
     */
    fun selectHistoryItem(item: HistoryItem) {
        _expression.value = item.expression
        _displayResult.value = item.result
    }
}

// --- ViewModel Factory ---
class CalculatorViewModelFactory(
    private val repository: CalculatorRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
