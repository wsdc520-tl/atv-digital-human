package com.example.digitalhuman

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * CryptoUtils - AES-GCM encryption/decryption using Android Keystore
 * Protects API Keys from plaintext storage in SharedPreferences.
 * 
 * Security notes:
 * - Uses AES/GCM/NoPadding with 256-bit keys
 * - Key is bound to Android Keystore, non-exportable
 * - Each encryption uses a random 12-byte IV
 * - IV is prepended to ciphertext (format: IV||CIPHERTEXT)
 * 
 * Usage:
 *   val encrypted = CryptoUtils.encrypt(context, "my-secret-key-alias", plainText)
 *   val decrypted = CryptoUtils.decrypt(context, "my-secret-key-alias", encrypted)
 */
object CryptoUtils {
    
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS_API_KEY = "digital_human_api_key_encryption"
    private const val TRANSFORM = KeyProperties.KEY_ALGORITHM_AES + "/" +
            KeyProperties.BLOCK_MODE_GCM + "/" +
            KeyProperties.ENCRYPTION_PADDING_NONE
    
    private const val GCM_IV_LENGTH = 12  // bytes
    private const val GCM_TAG_LENGTH = 16 // bytes (authentication tag)
    
    /**
     * Encrypts plaintext using AES-GCM with a Keystore-backed key.
     * Returns Base64-encoded string of (IV || Ciphertext || AuthTag).
     */
    fun encrypt(context: Context, plaintext: String): String? {
        if (plaintext.isBlank()) return null
        
        return try {
            val cipher = getCipher(true)
            val iv = cipher.iv
            
            // Encrypt
            val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            
            // Combine IV + ciphertext into single byte array
            val combined = ByteArray(iv.size + ciphertext.size).apply {
                System.arraycopy(iv, 0, this, 0, iv.size)
                System.arraycopy(ciphertext, 0, this, iv.size, ciphertext.size)
            }
            
            // Base64 encode for safe SharedPreferences storage
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            android.util.Log.e("CryptoUtils", "Encryption failed", e)
            null
        }
    }
    
    /**
     * Decrypts a Base64-encoded string (IV || Ciphertext) using AES-GCM.
     * Returns original plaintext or null on failure.
     */
    fun decrypt(context: Context, encodedCipherText: String?): String? {
        if (encodedCipherText.isNullOrEmpty()) return null
        
        return try {
            // Decode from Base64
            val combined = Base64.decode(encodedCipherText, Base64.NO_WRAP)
            
            // Extract IV (first 12 bytes)
            val iv = ByteArray(GCM_IV_LENGTH).apply {
                System.arraycopy(combined, 0, this, 0, GCM_IV_LENGTH)
            }
            
            // Extract ciphertext (remaining bytes)
            val ciphertext = ByteArray(combined.size - GCM_IV_LENGTH).apply {
                System.arraycopy(combined, GCM_IV_LENGTH, this, 0, size)
            }
            
            val cipher = getCipher(false)
            // Re-initialize cipher with stored IV
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))
            
            // Decrypt
            val plaintextBytes = cipher.doFinal(ciphertext)
            String(plaintextBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            android.util.Log.w("CryptoUtils", "Decryption failed - key may not be initialized", e)
            null
        }
    }
    
    /**
     * Gets or initializes the AES key from Android Keystore.
     * Creates a new key if it doesn't exist.
     */
    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        
        // Generate key if it doesn't exist
        if (!keyStore.containsAlias(KEY_ALIAS_API_KEY)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                KEYSTORE_PROVIDER
            )
            
            // Configure key generation parameters
            keyGenerator.init(
                KeyGenParameterSpec.Builder(
                    KEY_ALIAS_API_KEY,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            
            keyGenerator.generateKey()
            android.util.Log.d("CryptoUtils", "New encryption key generated in Keystore")
        }
        
        return keyStore.getKey(KEY_ALIAS_API_KEY, null) as SecretKey
    }
    
    /**
     * Creates and configures a Cipher instance for encryption or decryption.
     */
    private fun getCipher(forEncryption: Boolean): Cipher {
        val cipher = Cipher.getInstance(TRANSFORM)
        
        if (forEncryption) {
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        }
        
        return cipher
    }
    
    /**
     * Checks if the Keystore key has been initialized.
     */
    fun isKeyInitialized(context: Context): Boolean {
        return try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            keyStore.containsAlias(KEY_ALIAS_API_KEY)
        } catch (e: Exception) {
            false
        }
    }
}
