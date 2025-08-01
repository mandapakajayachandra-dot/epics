package com.ecampuspay.app.ui.student

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityTransactionHistoryBinding
import com.ecampuspay.app.ui.adapters.TransactionAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TransactionHistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTransactionHistoryBinding
    private val repository = FirebaseRepository()
    private lateinit var transactionAdapter: TransactionAdapter
    private var studentUid: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentUid = intent.getStringExtra("student_uid") ?: ""
        if (studentUid.isEmpty()) {
            Toast.makeText(this, "Student UID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        observeTransactions()
    }

    private fun setupViews() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@TransactionHistoryActivity)
            adapter = transactionAdapter
        }
    }

    private fun observeTransactions() {
        lifecycleScope.launch {
            repository.observeStudentTransactions(studentUid).collectLatest { transactions ->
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