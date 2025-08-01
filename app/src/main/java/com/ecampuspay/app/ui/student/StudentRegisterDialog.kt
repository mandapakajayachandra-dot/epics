package com.ecampuspay.app.ui.student

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.data.model.Student
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.DialogStudentRegisterBinding
import kotlinx.coroutines.launch
import java.util.*

class StudentRegisterDialog : DialogFragment() {
    private var _binding: DialogStudentRegisterBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var onStudentRegisteredListener: ((Student) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogStudentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            registerStudent()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun registerStudent() {
        val name = binding.etName.text.toString().trim()
        val roll = binding.etRoll.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val rfid = binding.etRfid.text.toString().trim()

        if (name.isEmpty() || roll.isEmpty() || email.isEmpty() || rfid.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                val uid = "UID${System.currentTimeMillis()}"
                val student = Student(
                    uid = uid,
                    name = name,
                    roll = roll,
                    email = email,
                    rfid = rfid,
                    balance = 0.0,
                    blocked = false
                )

                val success = repository.createStudent(student)
                if (success) {
                    Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show()
                    onStudentRegisteredListener?.invoke(student)
                    dismiss()
                } else {
                    Toast.makeText(context, "Registration failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Registration failed: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnRegister.isEnabled = true
            }
        }
    }

    fun setOnStudentRegisteredListener(listener: (Student) -> Unit) {
        onStudentRegisteredListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 