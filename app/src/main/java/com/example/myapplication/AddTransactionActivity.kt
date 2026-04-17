package com.example.myapplication

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.CashflowRepository
import com.example.myapplication.data.PurchaseInput
import com.example.myapplication.data.SaleInput
import com.example.myapplication.data.TransactionMode
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private val repository = CashflowRepository()
    private val calendar = Calendar.getInstance()

    private lateinit var mode: TransactionMode

    private lateinit var tvFormTitle: TextView
    private lateinit var tvFormSubtitle: TextView
    private lateinit var purchaseSection: LinearLayout
    private lateinit var saleSection: LinearLayout

    private lateinit var etInvoiceNo: EditText
    private lateinit var etSupplierName: EditText
    private lateinit var etPurchaseProductName: EditText
    private lateinit var etPurchaseSku: EditText
    private lateinit var etPurchaseCategory: EditText
    private lateinit var etPurchaseQuantity: EditText
    private lateinit var etPurchaseUnitCost: EditText
    private lateinit var etAdditionalCost: EditText
    private lateinit var rgPaymentStatus: RadioGroup
    private lateinit var tvPurchaseDate: TextView

    private lateinit var etReceiptNo: EditText
    private lateinit var etCustomerName: EditText
    private lateinit var etSaleProductName: EditText
    private lateinit var etSaleSku: EditText
    private lateinit var etSaleCategory: EditText
    private lateinit var etSaleQuantity: EditText
    private lateinit var etSaleUnitPrice: EditText
    private lateinit var etDiscountTotal: EditText
    private lateinit var etCashierName: EditText
    private lateinit var rgPaymentMethod: RadioGroup
    private lateinit var tvSaleDateTime: TextView

    private var selectedMillis: Long? = null
    private var userId: Long? = null
    private var displayName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        mode = TransactionMode.fromValue(intent.getStringExtra(DashboardActivity.EXTRA_TRANSACTION_MODE))
        userId = intent.getLongExtra(DashboardActivity.EXTRA_USER_ID, -1L).takeIf { it > 0 }
        displayName = intent.getStringExtra(DashboardActivity.EXTRA_DISPLAY_NAME).orEmpty()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAddTransaction)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        tvFormTitle = findViewById(R.id.tvFormTitle)
        tvFormSubtitle = findViewById(R.id.tvFormSubtitle)
        purchaseSection = findViewById(R.id.tvPurchaseSection)
        saleSection = findViewById(R.id.tvSaleSection)

        etInvoiceNo = findViewById(R.id.etInvoiceNo)
        etSupplierName = findViewById(R.id.etSupplierName)
        etPurchaseProductName = findViewById(R.id.etPurchaseProductName)
        etPurchaseSku = findViewById(R.id.etPurchaseSku)
        etPurchaseCategory = findViewById(R.id.etPurchaseCategory)
        etPurchaseQuantity = findViewById(R.id.etPurchaseQuantity)
        etPurchaseUnitCost = findViewById(R.id.etPurchaseUnitCost)
        etAdditionalCost = findViewById(R.id.etAdditionalCost)
        rgPaymentStatus = findViewById(R.id.rgPaymentStatus)
        tvPurchaseDate = findViewById(R.id.tvPurchaseDate)

        etReceiptNo = findViewById(R.id.etReceiptNo)
        etCustomerName = findViewById(R.id.etCustomerName)
        etSaleProductName = findViewById(R.id.etSaleProductName)
        etSaleSku = findViewById(R.id.etSaleSku)
        etSaleCategory = findViewById(R.id.etSaleCategory)
        etSaleQuantity = findViewById(R.id.etSaleQuantity)
        etSaleUnitPrice = findViewById(R.id.etSaleUnitPrice)
        etDiscountTotal = findViewById(R.id.etDiscountTotal)
        etCashierName = findViewById(R.id.etCashierName)
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod)
        tvSaleDateTime = findViewById(R.id.tvSaleDateTime)

        val btnSave = findViewById<MaterialButton>(R.id.btnSaveTransaction)

        applyMode()

        tvPurchaseDate.setOnClickListener {
            if (mode == TransactionMode.PURCHASE) {
                showDatePicker()
            }
        }

        tvSaleDateTime.setOnClickListener {
            if (mode == TransactionMode.SALE) {
                showDateTimePicker()
            }
        }

        btnSave.setOnClickListener { saveTransaction() }
    }

    private fun applyMode() {
        when (mode) {
            TransactionMode.PURCHASE -> {
                tvFormTitle.text = getString(R.string.purchase_label)
                tvFormSubtitle.text = getString(R.string.purchase_section_title)
                purchaseSection.visibility = View.VISIBLE
                saleSection.visibility = View.GONE
                tvPurchaseDate.text = getString(R.string.pick_date)
                if (displayName.isNotBlank()) {
                    etCashierName.setText(displayName)
                }
            }
            TransactionMode.SALE -> {
                tvFormTitle.text = getString(R.string.sale_label)
                tvFormSubtitle.text = getString(R.string.sale_section_title)
                purchaseSection.visibility = View.GONE
                saleSection.visibility = View.VISIBLE
                tvSaleDateTime.text = getString(R.string.pick_datetime)
                if (displayName.isNotBlank()) {
                    etCashierName.setText(displayName)
                }
            }
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                selectedMillis = calendar.timeInMillis
                tvPurchaseDate.text = formatDate(calendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showDateTimePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        calendar.apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            set(Calendar.HOUR_OF_DAY, hourOfDay)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        selectedMillis = calendar.timeInMillis
                        tvSaleDateTime.text = formatDateTime(calendar.timeInMillis)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTransaction() {
        val dateMillis = selectedMillis

        if (dateMillis == null) {
            Toast.makeText(this, getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT)
                .show()
            return
        }

        when (mode) {
            TransactionMode.PURCHASE -> savePurchase(dateMillis)
            TransactionMode.SALE -> saveSale(dateMillis)
        }
    }

    private fun savePurchase(dateMillis: Long) {
        val invoiceNo = etInvoiceNo.text?.toString()?.trim().orEmpty()
        val supplierName = etSupplierName.text?.toString()?.trim().orEmpty()
        val productName = etPurchaseProductName.text?.toString()?.trim().orEmpty()
        val sku = etPurchaseSku.text?.toString()?.trim().orEmpty()
        val category = etPurchaseCategory.text?.toString()?.trim().orEmpty()
        val quantity = etPurchaseQuantity.text?.toString()?.trim()?.toIntOrNull() ?: 0
        val unitCost = etPurchaseUnitCost.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val additionalCost = etAdditionalCost.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val paymentStatus = paymentStatusValue()

        if (invoiceNo.isBlank() || supplierName.isBlank() || productName.isBlank() || sku.isBlank() || category.isBlank() || quantity <= 0 || unitCost <= 0L || paymentStatus.isBlank()) {
            Toast.makeText(this, getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT)
                .show()
            return
        }

        lifecycleScope.launch {
            runCatching {
                repository.savePurchase(
                    PurchaseInput(
                        invoiceNo = invoiceNo,
                        purchaseAtMillis = dateMillis,
                        supplierName = supplierName,
                        productName = productName,
                        sku = sku,
                        category = category,
                        quantity = quantity,
                        unitCost = unitCost,
                        additionalCost = additionalCost,
                        paymentStatus = paymentStatus,
                        createdBy = userId
                    )
                )
            }.onSuccess {
                Toast.makeText(this@AddTransactionActivity, getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { error ->
                Toast.makeText(this@AddTransactionActivity, error.message ?: getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveSale(dateMillis: Long) {
        val receiptNo = etReceiptNo.text?.toString()?.trim().orEmpty()
        val customerName = etCustomerName.text?.toString()?.trim().orEmpty()
        val productName = etSaleProductName.text?.toString()?.trim().orEmpty()
        val sku = etSaleSku.text?.toString()?.trim().orEmpty()
        val category = etSaleCategory.text?.toString()?.trim().orEmpty()
        val quantity = etSaleQuantity.text?.toString()?.trim()?.toIntOrNull() ?: 0
        val unitPrice = etSaleUnitPrice.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val discountTotal = etDiscountTotal.text?.toString()?.trim()?.toLongOrNull() ?: 0L
        val paymentMethod = paymentMethodValue()
        val typedCashierName = etCashierName.text?.toString()?.trim().orEmpty()
        val cashierName = if (typedCashierName.isBlank()) displayName else typedCashierName

        if (receiptNo.isBlank() || productName.isBlank() || sku.isBlank() || category.isBlank() || quantity <= 0 || unitPrice <= 0L || paymentMethod.isBlank() || cashierName.isBlank()) {
            Toast.makeText(this, getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT)
                .show()
            return
        }

        lifecycleScope.launch {
            runCatching {
                repository.saveSale(
                    SaleInput(
                        receiptNo = receiptNo,
                        soldAtMillis = dateMillis,
                        customerName = customerName,
                        productName = productName,
                        sku = sku,
                        category = category,
                        quantity = quantity,
                        unitPrice = unitPrice,
                        discountTotal = discountTotal,
                        paymentMethod = paymentMethod,
                        cashierName = cashierName,
                        createdBy = userId
                    )
                )
            }.onSuccess {
                Toast.makeText(this@AddTransactionActivity, getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { error ->
                Toast.makeText(this@AddTransactionActivity, error.message ?: getString(R.string.transaction_validation_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun paymentStatusValue(): String {
        val selectedId = rgPaymentStatus.checkedRadioButtonId
        if (selectedId == View.NO_ID) return ""

        val radioButton = findViewById<RadioButton>(selectedId)
        return radioButton.text?.toString().orEmpty()
    }

    private fun paymentMethodValue(): String {
        val selectedId = rgPaymentMethod.checkedRadioButtonId
        if (selectedId == View.NO_ID) return ""

        val radioButton = findViewById<RadioButton>(selectedId)
        return radioButton.text?.toString().orEmpty()
    }

    private fun formatDate(dateMillis: Long): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        return dateFormat.format(dateMillis)
    }

    private fun formatDateTime(dateMillis: Long): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))
        return dateFormat.format(dateMillis)
    }
}