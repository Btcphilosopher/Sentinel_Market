package com.example.crypto

import android.util.Base64
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoEngine {

    // Generate RSA Keypair
    fun generateKeyPair(keySize: Int = 2048): KeyPair {
        val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
        keyPairGenerator.initialize(keySize)
        return keyPairGenerator.generateKeyPair()
    }

    // Convert Public Key to PEM string
    fun publicKeyToPem(publicKey: PublicKey): String {
        val encoded = Base64.encodeToString(publicKey.encoded, Base64.NO_WRAP)
        return "-----BEGIN PUBLIC KEY-----\n" +
                encoded.chunked(64).joinToString("\n") +
                "\n-----END PUBLIC KEY-----"
    }

    // Parse Public Key from PEM string
    fun pemToPublicKey(pem: String): PublicKey {
        val cleanPem = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val decoded = Base64.decode(cleanPem, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(decoded)
        val kf = KeyFactory.getInstance("RSA")
        return kf.generatePublic(spec)
    }

    // Convert Private Key to PEM string
    fun privateKeyToPem(privateKey: PrivateKey): String {
        val encoded = Base64.encodeToString(privateKey.encoded, Base64.NO_WRAP)
        return "-----BEGIN PRIVATE KEY-----\n" +
                encoded.chunked(64).joinToString("\n") +
                "\n-----END PRIVATE KEY-----"
    }

    // Parse Private Key from PEM string
    fun pemToPrivateKey(pem: String): PrivateKey {
        val cleanPem = pem
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val decoded = Base64.decode(cleanPem, Base64.DEFAULT)
        val spec = java.security.spec.PKCS8EncodedKeySpec(decoded)
        val kf = KeyFactory.getInstance("RSA")
        return kf.generatePrivate(spec)
    }

    // Generate Fingerprint from Public Key (SHA-256, hex-formatted)
    fun getFingerprint(publicKey: PublicKey): String {
        val md = MessageDigest.getInstance("SHA-256")
        val hash = md.digest(publicKey.encoded)
        return hash.joinToString("") { "%02X".format(it) }
            .chunked(4)
            .joinToString(" ")
    }

    // Sign message using Private Key
    fun sign(data: String, privateKey: PrivateKey): String {
        val signature = Signature.getInstance("SHA256withRSA")
        signature.initSign(privateKey)
        signature.update(data.toByteArray(Charsets.UTF_8))
        val signed = signature.sign()
        return Base64.encodeToString(signed, Base64.NO_WRAP)
    }

    // Verify signature using Public Key
    fun verify(data: String, signatureBase64: String, publicKey: PublicKey): Boolean {
        return try {
            val signature = Signature.getInstance("SHA256withRSA")
            signature.initVerify(publicKey)
            signature.update(data.toByteArray(Charsets.UTF_8))
            val sigBytes = Base64.decode(signatureBase64, Base64.DEFAULT)
            signature.verify(sigBytes)
        } catch (e: Exception) {
            false
        }
    }

    // Hybrid Encryption (AES + RSA)
    // Generates a random AES key, encrypts the data, encrypts the AES key with the public key,
    // and packages it into an ASCII-armored format.
    fun encrypt(data: String, recipientPublicKey: PublicKey, senderPrivateKey: PrivateKey, senderFingerprint: String, recipientFingerprint: String): String {
        try {
            // 1. Generate ephemeral AES key
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            val aesKey = keyGen.generateKey()

            // 2. Encrypt data with AES-CBC
            val aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey)
            val iv = aesCipher.iv
            val encryptedDataBytes = aesCipher.doFinal(data.toByteArray(Charsets.UTF_8))
            val encryptedDataBase64 = Base64.encodeToString(encryptedDataBytes, Base64.NO_WRAP)
            val ivBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)

            // 3. Encrypt AES key with Recipient's RSA Public Key
            val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
            rsaCipher.init(Cipher.ENCRYPT_MODE, recipientPublicKey)
            val encryptedKeyBytes = rsaCipher.doFinal(aesKey.encoded)
            val encryptedKeyBase64 = Base64.encodeToString(encryptedKeyBytes, Base64.NO_WRAP)

            // 4. Sign the original data using Sender's Private Key
            val signatureBase64 = sign(data, senderPrivateKey)

            // 5. Construct ASCII Armor
            return buildString {
                appendLine("-----BEGIN SENTINEL SECURE MESSAGE-----")
                appendLine("Version: Sentinel PGP v1.0")
                appendLine("Sender-Fingerprint: $senderFingerprint")
                appendLine("Recipient-Fingerprint: $recipientFingerprint")
                appendLine("Encrypted-Key: $encryptedKeyBase64")
                appendLine("IV: $ivBase64")
                appendLine("Signature: $signatureBase64")
                appendLine("")
                appendLine(encryptedDataBase64.chunked(64).joinToString("\n"))
                append("-----END SENTINEL SECURE MESSAGE-----")
            }
        } catch (e: Exception) {
            return "Encryption failed: ${e.localizedMessage}"
        }
    }

    // Hybrid Decryption (AES + RSA)
    // Recovers the AES key using the recipient's private key, decrypts the payload, and verifies the signature.
    fun decrypt(armoredMessage: String, recipientPrivateKey: PrivateKey, senderPublicKey: PublicKey): DecryptionResult {
        return try {
            val lines = armoredMessage.lines()
            var senderFingerprint = ""
            var recipientFingerprint = ""
            var encryptedKeyBase64 = ""
            var ivBase64 = ""
            var signatureBase64 = ""
            val dataLines = mutableListOf<String>()

            var isBody = false
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed == "-----BEGIN SENTINEL SECURE MESSAGE-----") continue
                if (trimmed == "-----END SENTINEL SECURE MESSAGE-----") continue
                if (trimmed.isEmpty()) {
                    isBody = true
                    continue
                }

                if (!isBody) {
                    when {
                        trimmed.startsWith("Sender-Fingerprint:") -> senderFingerprint = trimmed.substringAfter("Sender-Fingerprint:").trim()
                        trimmed.startsWith("Recipient-Fingerprint:") -> recipientFingerprint = trimmed.substringAfter("Recipient-Fingerprint:").trim()
                        trimmed.startsWith("Encrypted-Key:") -> encryptedKeyBase64 = trimmed.substringAfter("Encrypted-Key:").trim()
                        trimmed.startsWith("IV:") -> ivBase64 = trimmed.substringAfter("IV:").trim()
                        trimmed.startsWith("Signature:") -> signatureBase64 = trimmed.substringAfter("Signature:").trim()
                    }
                } else {
                    dataLines.add(trimmed)
                }
            }

            val encryptedDataBase64 = dataLines.joinToString("")

            // 1. Decrypt AES key with RSA Private Key
            val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
            rsaCipher.init(Cipher.DECRYPT_MODE, recipientPrivateKey)
            val encryptedKeyBytes = Base64.decode(encryptedKeyBase64, Base64.DEFAULT)
            val aesKeyBytes = rsaCipher.doFinal(encryptedKeyBytes)
            val aesKey = SecretKeySpec(aesKeyBytes, "AES")

            // 2. Decrypt data with AES-CBC
            val aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            val ivBytes = Base64.decode(ivBase64, Base64.DEFAULT)
            aesCipher.init(Cipher.DECRYPT_MODE, aesKey, IvParameterSpec(ivBytes))
            val encryptedDataBytes = Base64.decode(encryptedDataBase64, Base64.DEFAULT)
            val decryptedDataBytes = aesCipher.doFinal(encryptedDataBytes)
            val decryptedText = String(decryptedDataBytes, Charsets.UTF_8)

            // 3. Verify signature
            val isVerified = verify(decryptedText, signatureBase64, senderPublicKey)

            DecryptionResult.Success(decryptedText, isVerified, senderFingerprint)
        } catch (e: Exception) {
            DecryptionResult.Error("Decryption failed: ${e.localizedMessage}")
        }
    }

    sealed class DecryptionResult {
        data class Success(val text: String, val signatureVerified: Boolean, val senderFingerprint: String) : DecryptionResult()
        data class Error(val error: String) : DecryptionResult()
    }
}
