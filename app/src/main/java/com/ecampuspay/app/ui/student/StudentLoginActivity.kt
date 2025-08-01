package com.ecampuspay.app.ui.student

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.R
import com.ecampuspay.app.data.model.Student
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.ActivityStudentLoginBinding
import kotlinx.coroutines.launch

class StudentLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStudentLoginBinding
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViews()
        setupClickListeners()
    }

    private fun setupViews() {
        binding.toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnUid -> {
                        binding.tilUid.visibility = View.VISIBLE
                        binding.tilEmail.visibility = View.GONE
                    }
                    R.id.btnEmail -> {
                        binding.tilUid.visibility = View.GONE
                        binding.tilEmail.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val isUidLogin = binding.btnUid.isChecked
            if (isUidLogin) {
                handleUidLogin()
            } else {
                handleEmailLogin()
            }
        }

        binding.btnRegister.setOnClickListener {
            showRegisterDialog()
        }
    }

    private fun handleUidLogin() {
        val uid = binding.etUid.text.toString().trim()
        if (uid.isEmpty()) {
            binding.tilUid.error = "Please enter UID"
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val student = repository.getStudent(uid)
                if (student != null) {
                    // Store student data in SharedPreferences or pass to next activity
                    val intent = Intent(this@StudentLoginActivity, StudentDashboardActivity::class.java)
                    intent.putExtra("student_uid", uid)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@StudentLoginActivity, "Student not found", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentLoginActivity, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun handleEmailLogin() {
        val email = binding.etEmail.text.toString().trim()
        if (email.isEmpty()) {
            binding.tilEmail.error = "Please enter email"
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val student = repository.getStudentByEmail(email)
                if (student != null) {
                    val intent = Intent(this@StudentLoginActivity, StudentDashboardActivity::class.java)
                    intent.putExtra("student_uid", student.uid)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@StudentLoginActivity, "Student not found", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@StudentLoginActivity, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun showRegisterDialog() {
        val dialog = StudentRegisterDialog()
        dialog.setOnStudentRegisteredListener { student ->
            val intent = Intent(this, StudentDashboardActivity::class.java)
            intent.putExtra("student_uid", student.uid)
            startActivity(intent)
            finish()
        }
        dialog.show(supportFragmentManager, "register_dialog")
    }
} 