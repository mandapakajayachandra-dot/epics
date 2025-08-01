package com.ecampuspay.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ecampuspay.app.data.model.Transaction
import com.ecampuspay.app.databinding.ItemTransactionBinding

class TransactionAdapter : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TransactionViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(transaction: Transaction) {
            binding.tvTransactionType.text = when (transaction.type) {
                "payment" -> "Payment"
                "recharge" -> "Recharge"
                else -> "Transaction"
            }
            
            binding.tvAmount.text = "₹${transaction.amount}"
            binding.tvTimestamp.text = transaction.timestamp
            
            // Set color based on transaction type
            val color = when (transaction.type) {
                "payment" -> android.graphics.Color.RED
                "recharge" -> android.graphics.Color.GREEN
                else -> android.graphics.Color.BLUE
            }
            binding.tvAmount.setTextColor(color)
        }
    }

    private class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.transactionId == newItem.transactionId
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
} 