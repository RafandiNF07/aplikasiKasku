package com.example.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.FeedItem
import com.example.myapplication.databinding.ItemTransactionBinding
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter :
    ListAdapter<FeedItem, TransactionAdapter.TransactionViewHolder>(DiffCallback()) {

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

        fun bind(item: FeedItem) {
            val typeText = if (item.entryType == "PURCHASE") {
                itemView.context.getString(R.string.purchase_label)
            } else {
                itemView.context.getString(R.string.sale_label)
            }

            val typeColor = if (item.isPositive) {
                ContextCompat.getColor(itemView.context, R.color.incomeGreen)
            } else {
                ContextCompat.getColor(itemView.context, R.color.expenseRed)
            }

            binding.tvTransactionDate.text = "${item.dateLabel} • ${item.code}"
            binding.tvTransactionDescription.text = "${item.title}\n${item.subtitle}"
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

    class DiffCallback : DiffUtil.ItemCallback<FeedItem>() {
        override fun areItemsTheSame(oldItem: FeedItem, newItem: FeedItem): Boolean {
            return oldItem.entryType == newItem.entryType && oldItem.code == newItem.code
        }

        override fun areContentsTheSame(
            oldItem: FeedItem,
            newItem: FeedItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}