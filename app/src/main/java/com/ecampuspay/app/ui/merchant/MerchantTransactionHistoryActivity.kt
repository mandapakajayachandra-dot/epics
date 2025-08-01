package com.ecampuspay.app.ui.merchant

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityMerchantTransactionHistoryBinding
import com.ecampuspay.app.ui.adapters.TransactionAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MerchantTransactionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMerchantTransactionHistoryBinding
    private val repository = FirebaseRepository()
    private lateinit var transactionAdapter: TransactionAdapter
    private var merchantId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMerchantTransactionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        merchantId = intent.getStringExtra("merchant_id") ?: ""
        if (merchantId.isEmpty()) {
            Toast.makeText(this, "Merchant ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        observeTransactions()
    }

    private fun setupViews() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@MerchantTransactionHistoryActivity)
            adapter = transactionAdapter
        }
    }

    private fun observeTransactions() {
        lifecycleScope.launch {
            repository.observeMerchantTransactions(merchantId).collectLatest { transactions ->
                transactionAdapter.submitList(transactions)
                
                if (transactions.isEmpty()) {
                    binding.tvNoTransactions.visibility = android.view.View.VISIBLE
                    binding.rvTransactions.visibility = android.view.View.GONE
                } else {
                    binding.tvNoTransactions.visibility = android.view.View.GONE
                    binding.rvTransactions.visibility = android.view.View.VISIBLE
                }
            }
        }
    }
} 