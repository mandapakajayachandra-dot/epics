package com.ecampuspay.app.ui.student

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityRechargeBinding
import kotlinx.coroutines.launch

class RechargeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRechargeBinding
    private val repository = FirebaseRepository()
    private var studentUid: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRechargeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentUid = intent.getStringExtra("student_uid") ?: ""
        if (studentUid.isEmpty()) {
            Toast.makeText(this, "Student UID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
    }

    private fun setupViews() {
        binding.btnRecharge.setOnClickListener {
            processRecharge()
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun processRecharge() {
        val amountText = binding.etAmount.text.toString().trim()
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
        binding.btnRecharge.isEnabled = false

        lifecycleScope.launch {
            try {
                val success = repository.processRecharge(studentUid, amount)
                if (success) {
                    Toast.makeText(this@RechargeActivity, "Recharge successful!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@RechargeActivity, "Recharge failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RechargeActivity, "Recharge failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnRecharge.isEnabled = true
            }
        }
    }
} 