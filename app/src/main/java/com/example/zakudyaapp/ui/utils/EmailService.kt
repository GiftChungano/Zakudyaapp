package com.example.zakudyaapp.ui.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object EmailService {
    private const val EMAILJS_URL = "https://api.emailjs.com/api/v1.0/email/send"

    // Your exact EmailJS account credentials
    private const val SERVICE_ID = "service_19b8b3c"
    private const val TEMPLATE_ID = "template_kjosc8n"
    private const val USER_ID = "W29h4sA2dyi-rrfJh"

    suspend fun sendVerificationEmail(recipientEmail: String, otpCode: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(EMAILJS_URL)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                conn.doOutput = true

                // Comprehensive payload matching EmailJS template fields (to_email, name, email, otp_code)
                val jsonPayload = """
                    {
                      "service_id": "$SERVICE_ID",
                      "template_id": "$TEMPLATE_ID",
                      "user_id": "$USER_ID",
                      "template_params": {
                        "to_email": "$recipientEmail",
                        "email": "$recipientEmail",
                        "otp_code": "$otpCode",
                        "name": "Valued Customer",
                        "to_name": "Valued Customer",
                        "message": "Your Zakudya App verification OTP code is: $otpCode"
                      }
                    }
                """.trimIndent()

                OutputStreamWriter(conn.outputStream).use { writer ->
                    writer.write(jsonPayload)
                    writer.flush()
                }

                val responseCode = conn.responseCode
                if (responseCode !in 200..299) {
                    val errorStr = conn.errorStream?.bufferedReader()?.use { it.readText() }
                    println("EmailJS failed with code $responseCode: $errorStr")
                }
                responseCode in 200..299
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }
}
