package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeOpenWhatsApp(
    context: Context,
    digits: String,
    message: String,
    fallbackToast: String
) {
    val cleanDigits = digits.filter { it.isDigit() }.ifEmpty { "255610852319" }
    val uri = Uri.parse("https://wa.me/$cleanDigits?text=${Uri.encode(message)}")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: Exception) {
        Toast.makeText(context, "$fallbackToast (+$cleanDigits)", Toast.LENGTH_LONG).show()
    }
}

fun safeDialPhone(
    context: Context,
    phone: String,
    fallbackToast: String
) {
    val cleanPhone = phone.filter { it.isDigit() || it == '+' }.ifEmpty { "+255610852319" }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")))
    } catch (_: Exception) {
        Toast.makeText(context, "$fallbackToast ($cleanPhone)", Toast.LENGTH_LONG).show()
    }
}
