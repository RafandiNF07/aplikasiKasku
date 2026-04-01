package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.TransactionRepository
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var repository: TransactionRepository
    private lateinit var transactionAdapter: TransactionAdapter

    private lateinit var tvTotalBalance: TextView
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var rvTransactions: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDashboard)
        setSupportActionBar(toolbar)

        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvTotalIncome = findViewById(R.id.tvTotalIncome)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)
        tvEmpty = findViewById(R.id.tvEmptyTransactions)
        rvTransactions = findViewById(R.id.rvTransactions)

        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddTransaction)

        transactionAdapter = TransactionAdapter()
        rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = transactionAdapter
        }

        repository = TransactionRepository(AppDatabase.getInstance(this).transactionDao())

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTransactionActivity::class.java))
        }

        observeDashboardData()
    }

    private fun observeDashboardData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    repository.getSummaryFlow().collect { summary ->
                        val balance = summary.totalIncome - summary.totalExpense
                        tvTotalBalance.text = formatCurrency(balance)
                        tvTotalIncome.text = formatCurrency(summary.totalIncome)
                        tvTotalExpense.text = formatCurrency(summary.totalExpense)
                    }
                }
                launch {
                    repository.getTransactionsFlow().collect { transactions ->
                        transactionAdapter.submitList(transactions)
                        if (transactions.isEmpty()) {
                            tvEmpty.visibility = View.VISIBLE
                            rvTransactions.visibility = View.GONE
                        } else {
                            tvEmpty.visibility = View.GONE
                            rvTransactions.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }

    private fun formatCurrency(value: Long): String {
        val locale = Locale.forLanguageTag("id-ID")
        val numberFormat = NumberFormat.getCurrencyInstance(locale).apply {
            maximumFractionDigits = 0
        }
        return numberFormat.format(value)
    }
}