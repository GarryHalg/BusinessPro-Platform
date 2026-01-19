package com.businesspro.platform.core.security

import android.content.Context
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptionManager @Inject constructor(
    @ApplicationContext private val context: Context // Добавлено @Inject и @ApplicationContext
) {
    private val sharedPreferences = context.getSharedPreferences("encryption_prefs", Context.MODE_PRIVATE)
    private val keyAlias = "businesspro_encryption_key"

    fun encrypt(data: String): String {
        return try {
            // В реальном приложении используйте Android Keystore
            // Это упрощенная версия для разработки
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            val secretKey = getOrCreateSecretKey()
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(data.toByteArray(Charsets.UTF_8))

            // Сохраняем IV вместе с данными
            val combined = iv + encryptedBytes
            Base64.encodeToString(combined, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            data // В случае ошибки возвращаем исходные данные
        }
    }

    fun decrypt(encryptedData: String): String {
        return try {
            val combined = Base64.decode(encryptedData, Base64.DEFAULT)
            val iv = combined.copyOfRange(0, 16)
            val encryptedBytes = combined.copyOfRange(16, combined.size)

            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            val secretKey = getOrCreateSecretKey()
            cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(iv))

            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            encryptedData // В случае ошибки возвращаем исходные данные
        }
    }

    fun decryptIfNeeded(data: String): String {
        return try {
            // Пытаемся расшифровать, если это зашифрованная строка
            if (data.startsWith("enc:")) {
                decrypt(data.substring(4))
            } else {
                data
            }
        } catch (e: Exception) {
            data
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val savedKey = sharedPreferences.getString(keyAlias, null)

        return if (savedKey != null) {
            // Конвертируем строку обратно в SecretKey
            val keyBytes = Base64.decode(savedKey, Base64.DEFAULT)
            javax.crypto.spec.SecretKeySpec(keyBytes, "AES")
        } else {
            // Создаем новый ключ
            val keyGenerator = KeyGenerator.getInstance("AES")
            keyGenerator.init(256, SecureRandom())
            val newKey = keyGenerator.generateKey()

            // Сохраняем ключ
            val keyString = Base64.encodeToString(newKey.encoded, Base64.DEFAULT)
            sharedPreferences.edit().putString(keyAlias, keyString).apply()

            newKey
        }
    }
    fun initialize() {
        // Инициализация ключей, если нужно
        // Или просто оставьте пустым
    }
}