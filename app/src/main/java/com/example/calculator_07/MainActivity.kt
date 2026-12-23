package com.example.calculator_07

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var textDisplay: TextView
    private var currentInput = "0"
    private var firstValue: Double? = null
    private var currentOperator: String? = null
    private var isNewInput = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        textDisplay = findViewById(R.id.textDisplay)
        setupButtons()
    }

    private fun setupButtons() {
        val numberButtons = listOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        for ((id, value) in numberButtons) {
            findViewById<Button>(id).setOnClickListener { appendNumber(value) }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener { appendDot() }
        findViewById<Button>(R.id.btnAC).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnDEL).setOnClickListener { deleteLast() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { toggleSign() }

        val operatorButtons = listOf(
            R.id.btnAdd to "+",
            R.id.btnSub to "-",
            R.id.btnMul to "×",
            R.id.btnDiv to "/",
            R.id.btnMod to "%"
        )

        for ((id, op) in operatorButtons) {
            findViewById<Button>(id).setOnClickListener { setOperator(op) }
        }

        findViewById<Button>(R.id.btnEqual).setOnClickListener { calculateResult() }
    }

    private fun appendNumber(number: String) {
        if (isNewInput) {
            currentInput = number
            isNewInput = false
        } else {
            if (currentInput == "0") {
                currentInput = number
            } else {
                currentInput += number
            }
        }
        textDisplay.text = currentInput
    }

    private fun appendDot() {
        if (isNewInput) {
            currentInput = "0."
            isNewInput = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        textDisplay.text = currentInput
    }

    private fun clearAll() {
        currentInput = "0"
        firstValue = null
        currentOperator = null
        isNewInput = true
        textDisplay.text = currentInput
    }

    private fun deleteLast() {
        if (isNewInput) return
        if (currentInput.length > 1) {
            currentInput = currentInput.dropLast(1)
        } else {
            currentInput = "0"
            isNewInput = true
        }
        textDisplay.text = currentInput
    }

    private fun toggleSign() {
        if (currentInput == "0") return
        currentInput = if (currentInput.startsWith("-")) {
            currentInput.substring(1)
        } else {
            "-$currentInput"
        }
        textDisplay.text = currentInput
    }

    private fun setOperator(operator: String) {
        if (firstValue == null) {
            firstValue = currentInput.toDoubleOrNull() ?: 0.0
        } else if (!isNewInput) {
            calculate()
        }
        currentOperator = operator
        isNewInput = true
    }

    private fun calculate() {
        val secondValue = currentInput.toDoubleOrNull() ?: 0.0
        if (firstValue == null || currentOperator == null) return

        val result = when (currentOperator) {
            "+" -> firstValue!! + secondValue
            "-" -> firstValue!! - secondValue
            "×" -> firstValue!! * secondValue
            "/" -> {
                if (secondValue == 0.0) {
                    textDisplay.text = getString(R.string.error)
                    isNewInput = true
                    firstValue = null
                    currentOperator = null
                    return
                }
                firstValue!! / secondValue
            }
            "%" -> firstValue!! % secondValue
            else -> secondValue
        }

        currentInput = formatResult(result)
        firstValue = result
        textDisplay.text = currentInput
    }

    private fun calculateResult() {
        if (firstValue == null || currentOperator == null) return
        calculate()
        currentOperator = null
        firstValue = null
        isNewInput = true
    }

    private fun formatResult(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}
