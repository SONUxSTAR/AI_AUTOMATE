// Copyright 2024 Jules
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS-IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.securesnap.services

import android.util.Log
import com.securesnap.data.models.CaptureEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Properties
import javax.activation.DataHandler
import javax.activation.FileDataSource
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart

/**
 * Handles the sending of email alerts via SMTP.
 */
class EmailAlerter {

    companion object {
        private const val TAG = "EmailAlerter"
    }

    /**
     * Sends an email with the capture event details and photo attachment.
     * This is a suspend function that performs network operations on the IO dispatcher.
     */
    suspend fun sendEmailAlert(
        event: CaptureEvent,
        smtpHost: String,
        smtpPort: String,
        smtpUser: String,
        smtpPass: String,
        recipient: String
    ) = withContext(Dispatchers.IO) {
        Log.d(TAG, "Preparing to send email alert to $recipient")
        val props = Properties().apply {
            put("mail.smtp.host", smtpHost)
            put("mail.smtp.port", smtpPort)
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true") // Use STARTTLS
        }

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(smtpUser, smtpPass)
            }
        })

        try {
            val message = MimeMessage(session).apply {
                from = InternetAddress(smtpUser)
                addRecipient(Message.RecipientType.TO, InternetAddress(recipient))
                subject = "SecureSnap Intruder Alert!"
            }

            // Create the email body
            val multipart = MimeMultipart()

            // Body text part
            val textBodyPart = MimeBodyPart()
            textBodyPart.setText(buildEmailBody(event), "utf-8", "html")
            multipart.addBodyPart(textBodyPart)

            // Attachment part
            val photoFile = File(event.photoPath)
            if (photoFile.exists()) {
                val attachmentBodyPart = MimeBodyPart()
                val source = FileDataSource(photoFile)
                attachmentBodyPart.dataHandler = DataHandler(source)
                attachmentBodyPart.fileName = photoFile.name
                multipart.addBodyPart(attachmentBodyPart)
            } else {
                Log.w(TAG, "Photo file not found at ${event.photoPath}, sending email without attachment.")
            }

            message.setContent(multipart)

            Log.d(TAG, "Sending email...")
            Transport.send(message)
            Log.i(TAG, "Email sent successfully.")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email", e)
            // Re-throw or handle the exception as needed
            throw e
        }
    }

    private fun buildEmailBody(event: CaptureEvent): String {
        return """
            <html>
            <body>
                <h1>Intruder Detected!</h1>
                <p>An intruder attempt was detected on your device.</p>
                <h3>Event Details:</h3>
                <ul>
                    <li><b>Time:</b> ${event.timestamp}</li>
                    <li><b>Location:</b> ${
            if (event.latitude != null) "${event.latitude}, ${event.longitude}" else "Not available"
        }</li>
                    <li><b>Battery:</b> ${event.batteryLevel}%</li>
                    <li><b>Network:</b> ${event.networkType}</li>
                </ul>
                <p>A photo of the intruder is attached.</p>
            </body>
            </html>
        """.trimIndent()
    }
}
