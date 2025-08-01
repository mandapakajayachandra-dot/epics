package com.ecampuspay.app.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ecampuspay.app.R
import com.ecampuspay.app.databinding.ActivityMainBinding
import com.ecampuspay.app.ui.student.StudentLoginActivity
import com.ecampuspay.app.ui.merchant.MerchantLoginActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnStudentLogin.setOnClickListener {
            val intent = Intent(this, StudentLoginActivity::class.java)
            startActivity(intent)
        }

        binding.btnMerchantLogin.setOnClickListener {
            val intent = Intent(this, MerchantLoginActivity::class.java)
            startActivity(intent)
        }
    }
} 