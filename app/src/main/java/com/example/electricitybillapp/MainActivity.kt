package com.example.electricitybillapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    lateinit var spinnerMonth: Spinner
    lateinit var etUnit: EditText
    lateinit var rgRebate: RadioGroup
    lateinit var dbHelper: DatabaseHelper

    lateinit var btnCalculate: Button
    lateinit var tvResult: TextView
    lateinit var btnAbout: Button
    lateinit var btnViewHistory: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        // CONNECT VIEW
        spinnerMonth = findViewById(R.id.spinnerMonth)
        etUnit = findViewById(R.id.etUnit)
        rgRebate = findViewById(R.id.rgRebate)
        btnCalculate = findViewById(R.id.btn_calculate)
        tvResult = findViewById(R.id.tvResult)
        btnAbout = findViewById(R.id.btn_about)
        btnViewHistory = findViewById(R.id.btn_view_history)

        etUnit.requestFocus()

        // SPINNER MONTH DATA
        val months = arrayOf(
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            months
        )
        spinnerMonth.adapter = adapter

        // BUTTON CALCULATE
        btnCalculate.setOnClickListener {

            val month = spinnerMonth.selectedItem.toString()
            val unitText = etUnit.text.toString()

            if (unitText.isEmpty()) {
                Toast.makeText(this, "Please fill unit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val unit = unitText.toDouble()
            val totalCost = unit * 1500
            val rebate = totalCost * getRebate()
            val finalCost = totalCost - rebate

            tvResult.text = """
                Month: $month
                Total Cost: Rp $totalCost
                Rebate: Rp $rebate
                Final Cost: Rp $finalCost
            """.trimIndent()

            val success = dbHelper.insertData(
                month,
                unit,
                totalCost,
                rebate,
                finalCost
            )

            Toast.makeText(
                this,
                if (success) "Saved to history" else "Failed to save data",
                Toast.LENGTH_SHORT
            ).show()
        }

        // BUTTON VIEW HISTORY
        btnViewHistory.setOnClickListener {
            showHistoryDialog()
        }

        // BUTTON ABOUT
        btnAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun showHistoryDialog() {
        val cursor = dbHelper.getAllData()

        if (cursor.count == 0) {
            Toast.makeText(this, "No history data", Toast.LENGTH_SHORT).show()
            return
        }

        val sb = StringBuilder()
        while (cursor.moveToNext()) {
            val month = cursor.getString(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH)
            )
            val finalCost = cursor.getDouble(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL)
            )

            sb.append("Month: $month\n")
            sb.append("Final Cost: Rp $finalCost\n\n")
        }
        cursor.close()

        AlertDialog.Builder(this)
            .setTitle("History")
            .setMessage(sb.toString())
            .setPositiveButton("OK", null)
            .create()
            .apply {
                setOnShowListener {
                    findViewById<TextView>(android.R.id.message)
                        ?.setTextColor(Color.BLACK)
                }
            }
            .show()
    }

    private fun showAboutDialog() {
        val message = """
            application name: Electricity Bill
            subject: Mobile Technology & Development
            Name: Siti Khairunnisa © 2025
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("About")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .create()
            .apply {
                setOnShowListener {
                    findViewById<TextView>(android.R.id.message)
                        ?.setTextColor(Color.BLACK)
                }
            }
            .show()
    }

    private fun getRebate(): Double {
        val selectedId = rgRebate.checkedRadioButtonId
        if (selectedId == -1) return 0.0

        val rb = findViewById<RadioButton>(selectedId)
        return rb.text.toString().replace("%", "").toDouble() / 100
    }
}