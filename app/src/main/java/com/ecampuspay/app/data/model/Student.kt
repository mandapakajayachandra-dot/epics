package com.ecampuspay.app.data.model

data class Student(
    val uid: String = "",
    val name: String = "",
    val roll: String = "",
    val balance: Double = 0.0,
    val rfid: String = "",
    val blocked: Boolean = false,
    val email: String = ""
) 