package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.model.CompanyDefaults

object ContactIntents {
    fun dialPhone(context: Context, phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        safeStart(context, intent, "Unable to open phone dialer")
    }

    fun openWhatsApp(context: Context, phone: String = CompanyDefaults.WHATSAPP_PRIMARY, message: String = "Assalam-o-Alaikum Aqua Sweet Pakistan, I would like information about your RO systems.") {
        val digits = phone.filter { it.isDigit() }.let {
            if (it.startsWith("0")) "92${it.drop(1)}" else it
        }
        val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(message)}")
        safeStart(context, Intent(Intent.ACTION_VIEW, uri), "Unable to open WhatsApp")
    }

    fun sendEmail(context: Context, email: String = CompanyDefaults.EMAIL, subject: String = "Inquiry — Aqua Sweet Pakistan") {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        safeStart(context, intent, "No email app found")
    }

    fun openWebsite(context: Context, url: String) {
        if (url.isBlank()) return
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        safeStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(normalized)), "Unable to open website")
    }

    private fun safeStart(context: Context, intent: Intent, fallbackMsg: String) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
        }
    }
}
