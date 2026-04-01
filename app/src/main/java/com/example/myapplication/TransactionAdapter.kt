package com.example.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.TransactionEntity
import com.example.myapplication.databinding.ItemTransactionBinding
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter :
    ListAdapter<TransactionEntity, TransactionAdapter.TransactionViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TransactionEntity) {
            val isIncome = item.type == "INCOME"
            val typeText = if (isIncome) {
                itemView.context.getString(R.string.income_label)
            } else {
                itemView.context.getString(R.string.expense_label)
            }

            val typeColor = if (isIncome) {
                ContextCompat.getColor(itemView.context, R.color.incomeGreen)
            } else {
                ContextCompat.getColor(itemView.context, R.color.expenseRed)
            }

            binding.tvTransactionDate.text = item.transactionDate
            binding.tvTransactionDescription.text = item.description
            binding.tvTransactionType.text = typeText
            binding.tvTransactionType.setTextColor(typeColor)
            binding.tvTransactionAmount.text = formatCurrency(item.amount)
            binding.tvTransactionAmount.setTextColor(typeColor)
        }

        private fun formatCurrency(value: Long): String {
            val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                maximumFractionDigits = 0
            }
            return formatter.format(value)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<TransactionEntity>() {
        override fun areItemsTheSame(oldItem: TransactionEntity, newItem: TransactionEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: TransactionEntity,
            newItem: TransactionEntity
        ): Boolean {
            return oldItem == newItem
        }
    }
}