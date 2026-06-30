package com.flexda16.flexcalculator

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import net.objecthunter.exp4j.ExpressionBuilder
import net.objecthunter.exp4j.function.Function
import java.text.DecimalFormat

class MainActivity : Activity() {

    private lateinit var expressionEditText: EditText
    private lateinit var resultTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        expressionEditText = findViewById(R.id.Flexexpress)
        resultTextView = findViewById(R.id.Flexresult)

        setNumericOnClickListeners()
        setOperatorOnClickListeners()
    }

    private fun setNumericOnClickListeners() {
        val buttons = listOf(
            R.id.button_0, R.id.button_1, R.id.button_2, R.id.button_3,
            R.id.button_4, R.id.button_5, R.id.button_6, R.id.button_7,
            R.id.button_8, R.id.button_9, R.id.button_dot
        )

        val listener = View.OnClickListener { v ->
            val button = v as Button
            val textToAppend = button.text.toString()
            val currentText = expressionEditText.text.toString()
            
            if (currentText == "0" && textToAppend != ".") {
                expressionEditText.setText(textToAppend)
            } else {
                expressionEditText.append(textToAppend)
            }
            calculate(false)
        }

        buttons.forEach { id -> findViewById<Button>(id).setOnClickListener(listener) }
    }

    private fun setOperatorOnClickListeners() {
        // Basic Operators
        findViewById<Button>(R.id.button_plus).setOnClickListener { appendExpression("+") }
        findViewById<Button>(R.id.button_subtract).setOnClickListener { appendExpression("-") }
        findViewById<Button>(R.id.button_multiply).setOnClickListener { appendExpression("*") }
        findViewById<Button>(R.id.button_divide).setOnClickListener { appendExpression("/") }
        findViewById<Button>(R.id.button_percent).setOnClickListener { appendExpression("%") }

        // Brackets
        findViewById<Button>(R.id.button_bracket_open).setOnClickListener { appendExpression("(") }
        findViewById<Button>(R.id.button_bracket_close).setOnClickListener { appendExpression(")") }

        // Functions
        findViewById<Button>(R.id.Sinbutton).setOnClickListener { appendExpression("sin(") }
        findViewById<Button>(R.id.Cosbutton).setOnClickListener { appendExpression("cos(") }
        findViewById<Button>(R.id.button_tan).setOnClickListener { appendExpression("tan(") }

        // Actions
        findViewById<Button>(R.id.button_ac).setOnClickListener {
            expressionEditText.setText("0")
            resultTextView.text = ""
        }

        findViewById<Button>(R.id.Equalsbutton).setOnClickListener {
            calculate(true)
        }
    }

    private fun appendExpression(string: String) {
        val currentText = expressionEditText.text.toString()
        val operators = setOf("+", "-", "*", "/", "%")
        
        if (currentText == "0" && !string.startsWith(".")) {
            // Replace "0" if we are starting a function like sin( or opening a bracket (
            // but keep it if we are just adding an operator like "0+"
            if (string !in operators) {
                expressionEditText.setText(string)
            } else {
                expressionEditText.append(string)
            }
        } else {
            // Prevent multiple consecutive operators
            if (string in operators && currentText.isNotEmpty()) {
                val lastChar = currentText.last().toString()
                if (lastChar in operators) {
                    expressionEditText.setText(currentText.dropLast(1) + string)
                    return
                }
            }
            expressionEditText.append(string)
        }
        calculate(false)
    }

    private fun calculate(isFinal: Boolean) {
        val input = expressionEditText.text.toString()
        if (input.isEmpty() || input == "0") {
            if (isFinal) {
                 resultTextView.text = ""
            }
            return
        }

        try {
            // Define custom trig functions for Degrees
            val sinDeg = object : Function("sin", 1) {
                override fun apply(vararg args: Double): Double = Math.sin(Math.toRadians(args[0]))
            }
            val cosDeg = object : Function("cos", 1) {
                override fun apply(vararg args: Double): Double = Math.cos(Math.toRadians(args[0]))
            }
            val tanDeg = object : Function("tan", 1) {
                override fun apply(vararg args: Double): Double = Math.tan(Math.toRadians(args[0]))
            }

            // Replace % with /100
            val processedInput = input.replace("%", "/100")
            
            val expression = ExpressionBuilder(processedInput)
                .functions(sinDeg, cosDeg, tanDeg)
                .build()
            val result = expression.evaluate()
            
            if (result.isInfinite() || result.isNaN()) {
                if (isFinal) resultTextView.text = "Error"
                return
            }

            val longResult = result.toLong()
            val formattedResult = if (result == longResult.toDouble()) {
                longResult.toString()
            } else {
                DecimalFormat("#.##########").format(result)
            }

            if (isFinal) {
                expressionEditText.setText(formattedResult)
                resultTextView.text = ""
            } else {
                resultTextView.text = formattedResult
            }
        } catch (e: Exception) {
            if (isFinal) {
                resultTextView.text = "Error"
            }
        }
    }
}
