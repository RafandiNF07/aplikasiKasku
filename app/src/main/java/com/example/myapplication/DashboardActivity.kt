package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.CashflowRepository
import com.example.myapplication.data.DashboardSummary
import com.example.myapplication.data.TransactionMode
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_DISPLAY_NAME = "extra_display_name"
        const val EXTRA_TRANSACTION_MODE = "extra_transaction_mode"
    }

    private val repository = CashflowRepository()
    private lateinit var transactionAdapter: TransactionAdapter

    private lateinit var tvPurchaseSpend: TextView
    private lateinit var tvSalesRevenue: TextView
    private lateinit var tvStockBalance: TextView
    private lateinit var tvGrossProfit: TextView
    private lateinit var tvHpp: TextView
    private lateinit var tvWelcome: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var rvTransactions: RecyclerView

    private var userId: Long? = null
    private var displayName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDashboard)
        setSupportActionBar(toolbar)

        userId = intent.getLongExtra(EXTRA_USER_ID, -1L).takeIf { it > 0 }
        displayName = intent.getStringExtra(EXTRA_DISPLAY_NAME).orEmpty()

        tvWelcome = findViewById(R.id.tvWelcome)
        tvPurchaseSpend = findViewById(R.id.tvPurchaseSpend)
        tvSalesRevenue = findViewById(R.id.tvSalesRevenue)
        tvStockBalance = findViewById(R.id.tvStockBalance)
        tvGrossProfit = findViewById(R.id.tvGrossProfit)
        tvHpp = findViewById(R.id.tvHpp)
        tvEmpty = findViewById(R.id.tvEmptyTransactions)
        rvTransactions = findViewById(R.id.rvTransactions)

        val btnAddPurchase = findViewById<MaterialButton>(R.id.btnAddPurchase)
        val btnAddSale = findViewById<MaterialButton>(R.id.btnAddSale)

        transactionAdapter = TransactionAdapter()
        rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@DashboardActivity)
            adapter = transactionAdapter
        }

        tvWelcome.text = if (displayName.isBlank()) {
            getString(R.string.dashboard_title)
        } else {
            "Halo, $displayName"
        }

        btnAddPurchase.setOnClickListener {
            startTransactionForm(TransactionMode.PURCHASE)
        }

        btnAddSale.setOnClickListener {
            startTransactionForm(TransactionMode.SALE)
        }

        loadDashboard()
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun startTransactionForm(mode: TransactionMode) {
        startActivity(
            Intent(this, AddTransactionActivity::class.java).apply {
                putExtra(EXTRA_TRANSACTION_MODE, mode.name)
                putExtra(EXTRA_USER_ID, userId ?: -1L)
                putExtra(EXTRA_DISPLAY_NAME, displayName)
            }
        )
    }

    private fun loadDashboard() {
        lifecycleScope.launch {
            runCatching {
                val summary = repository.loadSummary()
                val feed = repository.loadRecentFeed()
                summary to feed
            }.onSuccess { (summary, feed) ->
                renderSummary(summary)
                transactionAdapter.submitList(feed)
                if (feed.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvTransactions.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvTransactions.visibility = View.VISIBLE
                }
            }.onFailure { error ->
                tvEmpty.visibility = View.VISIBLE
                tvEmpty.text = error.message ?: getString(R.string.empty_history)
                rvTransactions.visibility = View.GONE
            }
        }
    }

    private fun renderSummary(summary: DashboardSummary) {
        tvPurchaseSpend.text = formatCurrency(summary.totalPurchaseSpend)
        tvSalesRevenue.text = formatCurrency(summary.totalSalesRevenue)
        tvStockBalance.text = summary.stockBalance.toString()
        tvGrossProfit.text = formatCurrency(summary.grossProfit)
        tvHpp.text = formatCurrency(summary.totalHpp)
    }

    private fun formatCurrency(value: Long): String {
        val locale = Locale.forLanguageTag("id-ID")
        val numberFormat = NumberFormat.getCurrencyInstance(locale).apply {
            maximumFractionDigits = 0
        }
        return numberFormat.format(value)
    }
}