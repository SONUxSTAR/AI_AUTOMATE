package com.securesnap.util

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKeys
import java.io.File

class SecureStorageManager(private val context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    fun getEncryptedFile(path: String): EncryptedFile {
        return EncryptedFile.Builder(
            File(context.filesDir, path),
            context,
            masterKeyAlias,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
    }

    fun deleteEncryptedFile(path: String) {
        val file = File(context.filesDir, path)
        if (file.exists()) {
            file.delete()
        }
    }
}
