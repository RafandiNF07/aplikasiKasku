package com.example.myapplication

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.TransactionEntity
import com.example.myapplication.data.TransactionRepository
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var repository: TransactionRepository

    private lateinit var rgType: RadioGroup
    private lateinit var etAmount: EditText
    private lateinit var etDescription: EditText
    private lateinit var tvPickDate: TextView

    private var selectedDateMillis: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAddTransaction)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        rgType = findViewById(R.id.rgTransactionType)
        etAmount = findViewById(R.id.etAmount)
        etDescription = findViewById(R.id.etDescription)
        tvPickDate = findViewById(R.id.tvPickDate)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveTransaction)

        repository = TransactionRepository(AppDatabase.getInstance(this).transactionDao())

        tvPickDate.setOnClickListener {
            showDatePicker()
        }

        btnSave.setOnClickListener {
            saveTransaction()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val pickedCalendar = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedDateMillis = pickedCalendar.timeInMillis
                tvPickDate.text = formatDate(pickedCalendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTransaction() {
        val amount = etAmount.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val description = etDescription.text?.toString()?.trim().orEmpty()
        val dateMillis = selectedDateMillis

        val type = when (rgType.checkedRadioButtonId) {
            R.id.rbIncome -> "INCOME"
            R.id.rbExpense -> "EXPENSE"
            else -> null
        }

        if (type == null || amount <= 0L || description.isBlank() || dateMillis == null) {
            Toast.makeText(this, getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT)
                .show()
            return
        }

        val transaction = TransactionEntity(
            type = type,
            amount = amount,
            description = description,
            transactionDate = formatDate(dateMillis),
            transactionDateMillis = dateMillis
        )

        lifecycleScope.launch {
            repository.insertTransaction(transaction)
            Toast.makeText(
                this@AddTransactionActivity,
                getString(R.string.transaction_saved),
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }

    private fun formatDate(dateMillis: Long): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        return dateFormat.format(dateMillis)
    }
}