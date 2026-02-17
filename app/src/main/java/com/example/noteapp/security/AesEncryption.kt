package com.example.noteapp.security

import android.util.Log
import java.security.spec.KeySpec
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class AesEncryption {

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val ITERATION_COUNT = 1000
        private const val KEY_LENGTH = 256
        private const val GCM_TAG_LENGTH = 128
        private val SALT = "NotesLiteFixedSaltV1".toByteArray(Charsets.UTF_8) 
        private const val TAG = "AesEncryption"
    }

    private fun deriveKey(seed: String): SecretKey {
        // Normalize seed to ensure consistency
        val normalizedSeed = seed.lowercase().trim()
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec: KeySpec = PBEKeySpec(normalizedSeed.toCharArray(), SALT, ITERATION_COUNT, KEY_LENGTH)
        val tmp = factory.generateSecret(spec)
        return SecretKeySpec(tmp.encoded, "AES")
    }

    fun encrypt(data: ByteArray, seed: String): ByteArray {
        return try {
            val secretKey = deriveKey(seed)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            
            val iv = cipher.iv
            val encrypted = cipher.doFinal(data)
            
            // Combine IV and encrypted data
            iv + encrypted
        } catch (e: Exception) {
            Log.e(TAG, "Encryption error", e)
            throw e
        }
    }

    fun decrypt(data: ByteArray, seed: String): ByteArray {
        return try {
            val secretKey = deriveKey(seed)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            
            // GCM IV is 12 bytes
            if (data.size < 12) {
                throw IllegalArgumentException("Data too short to contain IV")
            }
            val iv = data.copyOfRange(0, 12)
            val encrypted = data.copyOfRange(12, data.size)
            
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

            cipher.doFinal(encrypted)
        } catch (e: Exception) {
            Log.e(TAG, "Decryption error for seed: $seed", e)
            throw e
        }
    }
}