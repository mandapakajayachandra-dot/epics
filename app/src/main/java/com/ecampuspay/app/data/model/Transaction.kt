package com.ecampuspay.app.data.model

data class Transaction(
    val transactionId: String = "",
    val from: String = "",
    val to: String = "",
    val amount: Double = 0.0,
    val timestamp: String = "",
    val type: String = "" // "recharge", "payment", "refund"
) 