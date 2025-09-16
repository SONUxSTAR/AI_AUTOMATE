package com.securesnap.services

import android.util.Log
import com.securesnap.data.models.CaptureEvent
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.Security
import java.util.Properties
import javax.activation.DataHandler
import javax.activation.DataSource
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMessage
import javax.mail.internet.MimeMultipart

class EmailAlerter {

    private val TAG = "EmailAlerter"

    // Adding a custom SSL socket factory provider for broader compatibility
    init {
        Security.addProvider(JSSEProvider())
    }

    fun sendEmailWithAttachment(
        smtpConfig: SmtpConfig,
        event: CaptureEvent,
        photoStream: InputStream
    ) {
        val props = Properties().apply {
            put("mail.smtp.host", smtpConfig.host)
            put("mail.smtp.socketFactory.port", smtpConfig.port)
            put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            put("mail.smtp.auth", "true")
            put("mail.smtp.port", smtpConfig.port)
        }

        val session = Session.getInstance(props, object : Authenticator() {
            override fun getPasswordAuthentication(): PasswordAuthentication {
                return PasswordAuthentication(smtpConfig.username, smtpConfig.password)
            }
        })

        try {
            val message = MimeMessage(session)
            message.setFrom(InternetAddress(smtpConfig.username))
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(smtpConfig.recipientEmail))
            message.subject = "SecureSnap Alert: Intruder Detected on Device"

            // Body
            val multipart = MimeMultipart()
            val textBodyPart = MimeBodyPart()
            textBodyPart.setText(buildEmailBody(event))
            multipart.addBodyPart(textBodyPart)

            // Attachment
            val attachmentBodyPart = MimeBodyPart()
            val dataSource = InputStreamDataSource(photoStream, "image/jpeg")
            attachmentBodyPart.dataHandler = DataHandler(dataSource)
            attachmentBodyPart.fileName = "intruder_photo.jpg"
            multipart.addBodyPart(attachmentBodyPart)

            message.setContent(multipart)

            Log.d(TAG, "Sending email...")
            Transport.send(message)
            Log.d(TAG, "Email sent successfully.")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email", e)
            throw e // Re-throw to let the worker handle the failure
        }
    }

    private fun buildEmailBody(event: CaptureEvent): String {
        return """
            An intruder attempt was detected on your device.

            Event Details:
            - Timestamp: ${event.timestamp}
            - Location: ${event.latitude}, ${event.longitude}
            - Battery: ${event.batteryLevel}%
            - Network: ${event.networkStatus}

            A photo of the intruder is attached to this email.
        """.trimIndent()
    }

    data class SmtpConfig(
        val host: String,
        val port: String,
        val username: String,
        val password: String, // TODO: Use Keystore to decrypt this before use
        val recipientEmail: String
    )

    // Helper class for javax.activation.DataSource from an InputStream
    private class InputStreamDataSource(private val inputStream: InputStream, private val type: String) : DataSource {
        override fun getInputStream(): InputStream = inputStream
        override fun getOutputStream(): OutputStream = throw UnsupportedOperationException("Not supported")
        override fun getContentType(): String = type
        override fun getName(): String = "InputStreamDataSource"
    }
}

// Custom SSL provider to fix issues on some Android versions
private class JSSEProvider : java.security.Provider(
    "HarmonyJSSE",
    1.0,
    "Harmony JSSE Provider"
) {
    init {
        put("SSLContext.TLS", "org.apache.harmony.xnet.provider.jsse.SSLContextImpl")
        put("Alg.Alias.SSLContext.TLSv1", "TLS")
        put("KeyManagerFactory.X509", "org.apache.harmony.xnet.provider.jsse.KeyManagerFactoryImpl")
        put("TrustManagerFactory.X509", "org.apache.harmony.xnet.provider.jsse.TrustManagerFactoryImpl")
    }
}
