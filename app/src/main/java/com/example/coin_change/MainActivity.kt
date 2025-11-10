package com.example.coin_change

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editTextFrom: EditText
    private lateinit var editTextTo: EditText
    private lateinit var keypad: GridLayout

    private val exchangeRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.8651,
        "JPY" to 151.23,
        "GBP" to 0.78,
        "AUD" to 1.55,
        "CAD" to 1.36,
        "CHF" to 0.91,
        "CNY" to 7.28,
        "KRW" to 1320.50,
        "VND" to 24300.0
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Khởi tạo các thành phần giao diện
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editTextFrom = findViewById(R.id.editTextFrom)
        editTextTo = findViewById(R.id.editTextTo)
        keypad = findViewById(R.id.keypad)

        // Gắn dữ liệu vào Spinner
        val currencies = exchangeRates.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        setupKeypad()
        setupListeners()
    }

    private fun setupKeypad() {
        for (i in 0 until keypad.childCount) {
            val button = keypad.getChildAt(i) as Button
            button.setOnClickListener {
                val text = button.text.toString()
                when (text) {
                    "CE" -> editTextFrom.setText("")
                    "⌫" -> {
                        val current = editTextFrom.text.toString()
                        if (current.isNotEmpty()) {
                            editTextFrom.setText(current.dropLast(1))
                        }
                    }
                    else -> {
                        editTextFrom.append(text)
                    }
                }
                convertCurrency()
            }
        }
    }

    private fun setupListeners() {
        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                convertCurrency()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                convertCurrency()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun convertCurrency() {
        val fromCurrency = spinnerFrom.selectedItem.toString()
        val toCurrency = spinnerTo.selectedItem.toString()
        val input = editTextFrom.text.toString()

        if (input.isEmpty()) {
            editTextTo.setText("")
            return
        }

        val amount = input.toDoubleOrNull() ?: return
        val fromRate = exchangeRates[fromCurrency] ?: 1.0
        val toRate = exchangeRates[toCurrency] ?: 1.0

        val result = amount / fromRate * toRate
        editTextTo.setText("%.2f".format(result))
    }
}
