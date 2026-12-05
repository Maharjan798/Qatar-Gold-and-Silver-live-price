package com.example.service

import android.content.Context
import android.widget.Toast

class NotificationService(private val context: Context) {
    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
