package com.ecampuspay.app.ui.merchant

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.ecampuspay.app.data.model.Merchant
import com.ecampuspay.app.data.repository.FirebaseRepository
import com.ecampuspay.app.databinding.DialogMerchantRegisterBinding
import kotlinx.coroutines.launch

class MerchantRegisterDialog : DialogFragment() {
    private var _binding: DialogMerchantRegisterBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var onMerchantRegisteredListener: ((Merchant) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogMerchantRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            registerMerchant()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun registerMerchant() {
        val name = binding.etName.text.toString().trim()
        val merchantId = binding.etMerchantId.text.toString().trim()

        if (name.isEmpty() || merchantId.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                val merchant = Merchant(
                    merchantId = merchantId,
                    name = name,
                    wallet = 0.0
                )

                val success = repository.createMerchant(merchant)
                if (success) {
                    Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show()
                    onMerchantRegisteredListener?.invoke(merchant)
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

    fun setOnMerchantRegisteredListener(listener: (Merchant) -> Unit) {
        onMerchantRegisteredListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 