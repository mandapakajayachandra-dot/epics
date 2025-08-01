package com.ecampuspay.app.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecampuspay.app.R
import com.ecampuspay.app.data.model.Student
import com.ecampuspay.app.data.model.Transaction
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityStudentDashboardBinding
import com.ecampuspay.app.ui.adapters.TransactionAdapter
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StudentDashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStudentDashboardBinding
    private val repository = FirebaseRepository()
    private lateinit var transactionAdapter: TransactionAdapter
    private var studentUid: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentUid = intent.getStringExtra("student_uid") ?: ""
        if (studentUid.isEmpty()) {
            Toast.makeText(this, "Student UID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        setupBottomNavigation()
        observeStudentData()
        observeTransactions()
    }

    private fun setupViews() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            layoutManager = LinearLayoutManager(this@StudentDashboardActivity)
            adapter = transactionAdapter
        }

        binding.btnRecharge.setOnClickListener {
            val intent = Intent(this, RechargeActivity::class.java)
            intent.putExtra("student_uid", studentUid)
            startActivity(intent)
        }

        binding.btnBlockRfid.setOnClickListener {
            toggleRfidStatus()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home
                    true
                }
                R.id.nav_history -> {
                    val intent = Intent(this, TransactionHistoryActivity::class.java)
                    intent.putExtra("student_uid", studentUid)
                    startActivity(intent)
                    true
                }
                R.id.nav_profile -> {
                    // Show profile info
                    showProfileInfo()
                    true
                }
                else -> false
            }
        }
    }

    private fun observeStudentData() {
        lifecycleScope.launch {
            repository.observeStudent(studentUid).collectLatest { student ->
                student?.let { updateStudentInfo(it) }
            }
        }
    }

    private fun observeTransactions() {
        lifecycleScope.launch {
            repository.observeStudentTransactions(studentUid).collectLatest { transactions ->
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

    private fun updateStudentInfo(student: Student) {
        binding.tvStudentName.text = student.name
        binding.tvStudentRoll.text = student.roll
        binding.tvBalance.text = "₹${student.balance}"
        binding.tvRfidStatus.text = if (student.blocked) "Blocked" else "Active"
        binding.btnBlockRfid.text = if (student.blocked) "Unblock RFID" else "Block RFID"
    }

    private fun toggleRfidStatus() {
        lifecycleScope.launch {
            try {
                val student = repository.getStudent(studentUid)
                student?.let {
                    val newStatus = !it.blocked
                    val success = repository.updateStudentRfidStatus(studentUid, newStatus)
                    if (success) {
                        val message = if (newStatus) "RFID Card Blocked" else "RFID Card Unblocked"
                        Toast.makeText(this@StudentDashboardActivity, message, Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@StudentDashboardActivity, "Failed to update RFID status", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentDashboardActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showProfileInfo() {
        lifecycleScope.launch {
            try {
                val student = repository.getStudent(studentUid)
                student?.let {
                    val message = """
                        Name: ${it.name}
                        Roll: ${it.roll}
                        Email: ${it.email}
                        RFID: ${it.rfid}
                        Status: ${if (it.blocked) "Blocked" else "Active"}
                    """.trimIndent()
                    
                    android.app.AlertDialog.Builder(this@StudentDashboardActivity)
                        .setTitle("Profile Information")
                        .setMessage(message)
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentDashboardActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.student_menu, menu)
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