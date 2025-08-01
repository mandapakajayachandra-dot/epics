package com.ecampuspay.app.ui.merchant

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityPaymentBinding
import kotlinx.coroutines.launch

class PaymentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentBinding
    private val repository = FirebaseRepository()
    private var merchantId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        merchantId = intent.getStringExtra("merchant_id") ?: ""
        if (merchantId.isEmpty()) {
            Toast.makeText(this, "Merchant ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
    }

    private fun setupViews() {
        binding.btnProcessPayment.setOnClickListener {
            processPayment()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun processPayment() {
        val studentUid = binding.etStudentUid.text.toString().trim()
        val amountText = binding.etAmount.text.toString().trim()

        if (studentUid.isEmpty()) {
            binding.tilStudentUid.error = "Please enter Student UID"
            return
        }

        if (amountText.isEmpty()) {
            binding.tilAmount.error = "Please enter amount"
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            binding.tilAmount.error = "Please enter a valid amount"
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnProcessPayment.isEnabled = false

        lifecycleScope.launch {
            try {
                val success = repository.processPayment(studentUid, merchantId, amount)
                if (success) {
                    Toast.makeText(this@PaymentActivity, "Payment processed successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@PaymentActivity, "Payment failed. Check student balance.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PaymentActivity, "Payment failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnProcessPayment.isEnabled = true
            }
        }
    }
} 