package com.ecampuspay.app.ui.merchant

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecampuspay.app.R
import com.ecampuspay.app.data.model.Merchant
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityMerchantDashboardBinding
import com.ecampuspay.app.ui.adapters.TransactionAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MerchantDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMerchantDashboardBinding
    private val repository = FirebaseRepository()
    private lateinit var transactionAdapter: TransactionAdapter
    private var merchantId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMerchantDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        merchantId = intent.getStringExtra("merchant_id") ?: ""
        if (merchantId.isEmpty()) {
            Toast.makeText(this, "Merchant ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        observeMerchantData()
        observeTransactions()
    }

    private fun setupViews() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@MerchantDashboardActivity)
            adapter = transactionAdapter
        }

        binding.btnPayment.setOnClickListener {
            val intent = Intent(this, PaymentActivity::class.java)
            intent.putExtra("merchant_id", merchantId)
            startActivity(intent)
        }

        binding.btnHistory.setOnClickListener {
            val intent = Intent(this, MerchantTransactionHistoryActivity::class.java)
            intent.putExtra("merchant_id", merchantId)
            startActivity(intent)
        }
    }

    private fun observeMerchantData() {
        lifecycleScope.launch {
            repository.observeMerchant(merchantId).collectLatest { merchant ->
                merchant?.let { updateMerchantInfo(it) }
            }
        }
    }

    private fun observeTransactions() {
        lifecycleScope.launch {
            repository.observeMerchantTransactions(merchantId).collectLatest { transactions ->
                val recentTransactions = transactions.take(5) // Show only recent 5
                transactionAdapter.submitList(recentTransactions)
                
                if (recentTransactions.isEmpty()) {
                    binding.tvNoTransactions.visibility = android.view.View.VISIBLE
                } else {
                    binding.tvNoTransactions.visibility = android.view.View.GONE
                }
            }
        }
    }

    private fun updateMerchantInfo(merchant: Merchant) {
        binding.tvMerchantName.text = merchant.name
        binding.tvWallet.text = "₹${merchant.wallet}"
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.merchant_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                // Navigate back to main activity
                val intent = Intent(this, com.ecampuspay.app.ui.MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
} 