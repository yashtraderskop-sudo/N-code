package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NCode
import com.example.data.NCodeDatabase
import com.example.data.NCodeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Stack

class NCodeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NCodeRepository
    val historyList: StateFlow<List<NCode>>

    init {
        val database = NCodeDatabase.getDatabase(application)
        repository = NCodeRepository(database.nCodeDao())
        historyList = repository.allNCodes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Stores the raw input string (containing digits like "123", operators like "+", "-", "×", "÷")
    private val _rawInput = MutableStateFlow("")
    val rawInput: StateFlow<String> = _rawInput.asStateFlow()

    // Stores the current evaluation result of the raw input
    private val _calculationResult = MutableStateFlow("")
    val calculationResult: StateFlow<String> = _calculationResult.asStateFlow()

    // Flag for displaying a temporary toast-like message
    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    // Flag to manage the active tab: 0 for direct generator, 1 for math calculator
    private val _activeTab = MutableStateFlow(0)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    /**
     * Set active tab (0 for Generator, 1 for Calculator)
     */
    fun selectTab(tabIndex: Int) {
        _activeTab.value = tabIndex
        clearInput()
    }

    /**
     * Digit translation mapping:
     * K=1, L=2, M=3, N=4, O=5, P=6, Q=7, R=8, S=9, Z=0
     */
    fun convertDigitsToNCode(input: String): String {
        if (input.isEmpty()) return ""
        
        // Match sequences of digits to translate them
        val digitRegex = Regex("\\d+")
        return digitRegex.replace(input) { matchResult ->
            val digits = matchResult.value
            val mapped = digits.map { char ->
                when (char) {
                    '1' -> 'K'
                    '2' -> 'L'
                    '3' -> 'M'
                    '4' -> 'N'
                    '5' -> 'O'
                    '6' -> 'P'
                    '7' -> 'Q'
                    '8' -> 'R'
                    '9' -> 'S'
                    '0' -> 'Z'
                    else -> char
                }
            }.joinToString("")
            "N$mapped"
        }
    }

    fun onKeyPress(key: String) {
        val current = _rawInput.value
        when (key) {
            "C" -> clearInput()
            "⌫" -> {
                if (current.isNotEmpty()) {
                    // Check if there is a trailing space (for operators), delete it and the operator
                    if (current.endsWith(" ")) {
                        _rawInput.value = current.dropLast(3)
                    } else {
                        _rawInput.value = current.dropLast(1)
                    }
                    autoEvaluate()
                }
            }
            "+", "-", "×", "÷" -> {
                if (current.isEmpty()) {
                    if (key == "-") {
                        _rawInput.value = "-"
                    }
                    return
                }
                
                // If it ends with an operator already, replace it
                val trimmed = current.trim()
                if (trimmed.endsWith("+") || trimmed.endsWith("-") || trimmed.endsWith("×") || trimmed.endsWith("÷")) {
                    _rawInput.value = current.dropLast(3) + " $key "
                } else {
                    _rawInput.value = "$current $key "
                }
            }
            "." -> {
                // Prevent multiple decimals in the same number block
                val lastBlock = current.split(Regex("[\\s+×÷-]")).lastOrNull() ?: ""
                if (!lastBlock.contains(".")) {
                    _rawInput.value = current + key
                    autoEvaluate()
                }
            }
            "=" -> {
                if (current.isNotEmpty()) {
                    evaluateAndSetResult()
                }
            }
            else -> {
                // Digits (0-9)
                _rawInput.value = current + key
                autoEvaluate()
            }
        }
    }

    private fun clearInput() {
        _rawInput.value = ""
        _calculationResult.value = ""
    }

    private fun autoEvaluate() {
        val input = _rawInput.value.trim()
        // Evaluate on the fly ONLY if it contains math operations AND ends with a valid digit / point
        if (input.contains(Regex("[+×÷-]")) && input.lastOrNull()?.isDigit() == true) {
            val eval = evaluateExpression(input)
            if (eval.isNotEmpty() && eval != "Error") {
                _calculationResult.value = eval
            }
        } else {
            // Keep current result if empty, otherwise clear live calculation panel when operator is trailing
            if (input.isEmpty()) {
                _calculationResult.value = ""
            }
        }
    }

    private fun evaluateAndSetResult() {
        val input = _rawInput.value.trim()
        // If expression is unfinished, do not perform full evaluation
        if (input.endsWith("+") || input.endsWith("-") || input.endsWith("×") || input.endsWith("÷") || input.endsWith(".")) {
            _toastEvent.value = "अपूर्ण समीकरण!" // "Incomplete equation!"
            return
        }
        val eval = evaluateExpression(input)
        if (eval == "Error") {
            _toastEvent.value = "त्रुटी: अवैध समीकरण!" // "Error: Invalid equation!"
            _calculationResult.value = ""
        } else if (eval.isNotEmpty()) {
            // Automatically log math calculation to Local History for user convenience
            saveCurrentCodeToHistory("गणना: $input = $eval")
            _rawInput.value = eval
            _calculationResult.value = ""
        }
    }

    fun saveCurrentCodeToHistory(title: String = "") {
        val raw = _rawInput.value.trim()
        val translated = convertDigitsToNCode(raw)
        
        if (raw.isEmpty()) {
            _toastEvent.value = "मजकूर रिकामा आहे!" // "Content is empty!"
            return
        }

        viewModelScope.launch {
            val label = title.ifBlank { "N-Code ${System.currentTimeMillis() % 1000}" }
            repository.insert(
                NCode(
                    digits = raw,
                    code = translated,
                    title = label
                )
            )
            _toastEvent.value = "कोड जतन केला!" // "Code saved!"
        }
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
            _toastEvent.value = "इतिहास हटवला!" // "Deleted from history!"
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
            _toastEvent.value = "सर्व इतिहास पुसला!" // "All history cleared!"
        }
    }

    fun copyToClipboard(text: String) {
        if (text.isEmpty()) return
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("NCode", text)
        clipboard.setPrimaryClip(clip)
        _toastEvent.value = "क्लिपबोर्डवर कॉपी केले!" // "Copied to clipboard!"
    }

    fun clearToast() {
        _toastEvent.value = null
    }

    /**
     * Expression parser for evaluating direct math input.
     * Supports basic +, -, *, / priority.
     */
    private fun evaluateExpression(exprRaw: String): String {
        val expr = exprRaw.replace("×", "*").replace("÷", "/").replace(" ", "")
        if (expr.isEmpty()) return ""
        
        // Basic syntax validation
        if (expr.startsWith("+") || expr.startsWith("*") || expr.startsWith("/") || expr.startsWith("-") && expr.length == 1) {
            return ""
        }
        
        return try {
            val value = parseExpression(expr)
            // Format result
            if (value.isInfinite() || value.isNaN()) {
                "Error"
            } else if (value % 1.0 == 0.0) {
                value.toLong().toString()
            } else {
                BigDecimal(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            }
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun parseExpression(expression: String): Double {
        if (expression.isEmpty()) return 0.0
        
        val tokens = tokenize(expression)
        if (tokens.isEmpty()) return 0.0
        
        val values = Stack<Double>()
        val ops = Stack<Char>()
        
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            
            // Check for negative numbers: if first token is '-' or after an operator
            if (token == "-" && (i == 0 || isOperator(tokens[i - 1][0]))) {
                // This is a unary minus
                if (i + 1 < tokens.size) {
                    val nextToken = tokens[i + 1]
                    val num = nextToken.toDoubleOrNull()
                    if (num != null) {
                        values.push(-num)
                        i += 2
                        continue
                    }
                }
            }
            
            val doubleValue = token.toDoubleOrNull()
            if (doubleValue != null) {
                values.push(doubleValue)
            } else if (token.length == 1 && isOperator(token[0])) {
                val op = token[0]
                while (ops.isNotEmpty() && hasPrecedence(op, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()))
                }
                ops.push(op)
            }
            i++
        }
        
        while (ops.isNotEmpty()) {
            if (values.size < 2) return 0.0 // Guard against invalid syntax
            values.push(applyOp(ops.pop(), values.pop(), values.pop()))
        }
        
        return if (values.isNotEmpty()) values.pop() else 0.0
    }

    private fun tokenize(expr: String): List<String> {
        val result = mutableListOf<String>()
        var currentNum = StringBuilder()
        
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            if (c.isDigit() || c == '.') {
                currentNum.append(c)
            } else {
                if (currentNum.isNotEmpty()) {
                    result.add(currentNum.toString())
                    currentNum = StringBuilder()
                }
                result.add(c.toString())
            }
            i++
        }
        
        if (currentNum.isNotEmpty()) {
            result.add(currentNum.toString())
        }
        
        return result
    }

    private fun isOperator(c: Char): Boolean {
        return c == '+' || c == '-' || c == '*' || c == '/'
    }

    private fun hasPrecedence(op1: Char, op2: Char): Boolean {
        if (op2 == '(' || op2 == ')') return false
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-')) return false
        return true
    }

    private fun applyOp(op: Char, b: Double, a: Double): Double {
        return when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> {
                if (b == 0.0) Double.NaN else a / b
            }
            else -> 0.0
        }
    }
}
