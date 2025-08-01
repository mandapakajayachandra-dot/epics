package com.ecampuspay.app.ui.merchant

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.data.model.Merchant
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityMerchantLoginBinding
import kotlinx.coroutines.launch

class MerchantLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMerchantLoginBinding
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMerchantLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            handleLogin()
        }

        binding.btnRegister.setOnClickListener {
            showRegisterDialog()
        }
    }

    private fun handleLogin() {
        val merchantId = binding.etMerchantId.text.toString().trim()
        if (merchantId.isEmpty()) {
            binding.tilMerchantId.error = "Please enter Merchant ID"
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val merchant = repository.getMerchant(merchantId)
                if (merchant != null) {
                    val intent = Intent(this@MerchantLoginActivity, MerchantDashboardActivity::class.java)
                    intent.putExtra("merchant_id", merchantId)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@MerchantLoginActivity, "Merchant not found", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MerchantLoginActivity, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun showRegisterDialog() {
        val dialog = MerchantRegisterDialog()
        dialog.setOnMerchantRegisteredListener { merchant ->
            val intent = Intent(this, MerchantDashboardActivity::class.java)
            intent.putExtra("merchant_id", merchant.merchantId)
            startActivity(intent)
            finish()
        }
        dialog.show(supportFragmentManager, "register_dialog")
    }
} 