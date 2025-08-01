package com.ecampuspay.app.data.repository

import com.ecampuspay.app.data.model.Student
import com.ecampuspay.app.data.model.Merchant
import com.ecampuspay.app.data.model.Transaction
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class FirebaseRepository {
    private val database = FirebaseDatabase.getInstance()
    private val studentsRef = database.getReference("students")
    private val merchantsRef = database.getReference("merchants")
    private val transactionsRef = database.getReference("transactions")

    // Student operations
    suspend fun getStudent(uid: String): Student? {
        return try {
            val snapshot = studentsRef.child(uid).get().await()
            snapshot.getValue(Student::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getStudentByEmail(email: String): Student? {
        return try {
            val snapshot = studentsRef.orderByChild("email").equalTo(email).get().await()
            snapshot.children.firstOrNull()?.getValue(Student::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createStudent(student: Student): Boolean {
        return try {
            studentsRef.child(student.uid).setValue(student).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateStudentBalance(uid: String, newBalance: Double): Boolean {
        return try {
            studentsRef.child(uid).child("balance").setValue(newBalance).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateStudentRfidStatus(uid: String, blocked: Boolean): Boolean {
        return try {
            studentsRef.child(uid).child("blocked").setValue(blocked).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun observeStudent(uid: String): Flow<Student?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val student = snapshot.getValue(Student::class.java)
                trySend(student)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        studentsRef.child(uid).addValueEventListener(listener)
        awaitClose { studentsRef.child(uid).removeEventListener(listener) }
    }

    // Merchant operations
    suspend fun getMerchant(merchantId: String): Merchant? {
        return try {
            val snapshot = merchantsRef.child(merchantId).get().await()
            snapshot.getValue(Merchant::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createMerchant(merchant: Merchant): Boolean {
        return try {
            merchantsRef.child(merchant.merchantId).setValue(merchant).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateMerchantWallet(merchantId: String, newWallet: Double): Boolean {
        return try {
            merchantsRef.child(merchantId).child("wallet").setValue(newWallet).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun observeMerchant(merchantId: String): Flow<Merchant?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val merchant = snapshot.getValue(Merchant::class.java)
                trySend(merchant)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        merchantsRef.child(merchantId).addValueEventListener(listener)
        awaitClose { merchantsRef.child(merchantId).removeEventListener(listener) }
    }

    // Transaction operations
    suspend fun createTransaction(transaction: Transaction): Boolean {
        return try {
            val transactionId = transactionsRef.push().key ?: return false
            val transactionWithId = transaction.copy(transactionId = transactionId)
            transactionsRef.child(transactionId).setValue(transactionWithId).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getStudentTransactions(studentUid: String): List<Transaction> {
        return try {
            val snapshot = transactionsRef.orderByChild("from").equalTo(studentUid).get().await()
            snapshot.children.mapNotNull { it.getValue(Transaction::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getMerchantTransactions(merchantId: String): List<Transaction> {
        return try {
            val snapshot = transactionsRef.orderByChild("to").equalTo(merchantId).get().await()
            snapshot.children.mapNotNull { it.getValue(Transaction::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun observeStudentTransactions(studentUid: String): Flow<List<Transaction>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val transactions = snapshot.children.mapNotNull { 
                    it.getValue(Transaction::class.java) 
                }.filter { it.from == studentUid }
                trySend(transactions)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        transactionsRef.addValueEventListener(listener)
        awaitClose { transactionsRef.removeEventListener(listener) }
    }

    fun observeMerchantTransactions(merchantId: String): Flow<List<Transaction>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val transactions = snapshot.children.mapNotNull { 
                    it.getValue(Transaction::class.java) 
                }.filter { it.to == merchantId }
                trySend(transactions)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        transactionsRef.addValueEventListener(listener)
        awaitClose { transactionsRef.removeEventListener(listener) }
    }

    // Utility functions
    fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    suspend fun processPayment(
        studentUid: String,
        merchantId: String,
        amount: Double
    ): Boolean {
        return try {
            val student = getStudent(studentUid) ?: return false
            val merchant = getMerchant(merchantId) ?: return false

            if (student.balance < amount) return false

            // Update student balance
            val newStudentBalance = student.balance - amount
            updateStudentBalance(studentUid, newStudentBalance)

            // Update merchant wallet
            val newMerchantWallet = merchant.wallet + amount
            updateMerchantWallet(merchantId, newMerchantWallet)

            // Create transaction
            val transaction = Transaction(
                from = studentUid,
                to = merchantId,
                amount = amount,
                timestamp = getCurrentTimestamp(),
                type = "payment"
            )
            createTransaction(transaction)

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun processRecharge(
        studentUid: String,
        amount: Double
    ): Boolean {
        return try {
            val student = getStudent(studentUid) ?: return false

            // Update student balance
            val newBalance = student.balance + amount
            updateStudentBalance(studentUid, newBalance)

            // Create transaction
            val transaction = Transaction(
                from = "SYSTEM",
                to = studentUid,
                amount = amount,
                timestamp = getCurrentTimestamp(),
                type = "recharge"
            )
            createTransaction(transaction)

            true
        } catch (e: Exception) {
            false
        }
    }
} 