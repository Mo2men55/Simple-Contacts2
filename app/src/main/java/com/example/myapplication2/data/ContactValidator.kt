package com.example.myapplication2.data

object ContactValidator {
    fun nameError(name: String): Boolean = name.isBlank()
    fun phoneError(phone: String): Boolean = phone.isBlank()
}
