package com.securenotes.app

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class VaultStorage(context: Context) {
    private val root = File(context.filesDir, "secure-vault").apply { mkdirs() }
    private val mainMeta = File(root, "vault.meta")
    private val mainData = File(root, "vault.data")
    private val decoyMeta = File(root, "decoy.meta")
    private val decoyData = File(root, "decoy.data")
    private val automaticBackup = File(root, "automatic-backup.snb")

    fun exists() = mainMeta.isFile && mainData.isFile

    fun create(pin: String, data: VaultData = VaultData()): VaultSession {
        val master = randomBytes(32)
        writeVault(mainMeta, mainData, pin, master, data)
        return VaultSession(master, false)
    }

    fun unlock(pin: String): Pair<VaultSession, VaultData>? {
        if (!exists()) return null
        unwrap(mainMeta, mainData, pin)?.let { return it }
        return unwrap(decoyMeta, decoyData, pin)?.let { (session, data) ->
            session.copy(decoy = true) to data
        }
    }

    fun save(session: VaultSession, data: VaultData) {
        val target = if (session.decoy) decoyData else mainData
        val encrypted = encrypt(data.toJson().toString().toByteArray(Charsets.UTF_8), session.masterKey)
        atomicWrite(target, encrypted)
        if (!session.decoy && data.driveBackup) atomicWrite(automaticBackup, exportMainVault())
    }

    fun changePin(session: VaultSession, newPin: String) {
        val meta = if (session.decoy) decoyMeta else mainMeta
        atomicWrite(meta, createMeta(newPin, session.masterKey))
    }

    fun createDecoy(pin: String, data: VaultData = VaultData(notes = decoyNotes())) {
        writeVault(decoyMeta, decoyData, pin, randomBytes(32), data)
    }

    fun removeDecoy() {
        decoyMeta.delete(); decoyData.delete()
    }

    fun exportMainVault(): ByteArray {
        val wrapper = JSONObject()
            .put("meta", Base64.encodeToString(mainMeta.readBytes(), Base64.NO_WRAP))
            .put("data", Base64.encodeToString(mainData.readBytes(), Base64.NO_WRAP))
            .put("format", 1)
        return wrapper.toString().toByteArray(Charsets.UTF_8)
    }

    fun importVault(bytes: ByteArray, pin: String): Boolean {
        return try {
            val wrapper = JSONObject(String(bytes, Charsets.UTF_8))
            val metaBytes = Base64.decode(wrapper.getString("meta"), Base64.DEFAULT)
            val dataBytes = Base64.decode(wrapper.getString("data"), Base64.DEFAULT)
            val meta = JSONObject(String(metaBytes, Charsets.UTF_8))
            val master = unwrapMaster(pin, meta) ?: return false
            JSONObject(String(decrypt(dataBytes, master), Charsets.UTF_8)).toVaultData()
            atomicWrite(mainMeta, metaBytes)
            atomicWrite(mainData, dataBytes)
            true
        } catch (_: Throwable) { false }
    }

    private fun unwrap(metaFile: File, dataFile: File, pin: String): Pair<VaultSession, VaultData>? {
        if (!metaFile.isFile || !dataFile.isFile) return null
        return try {
            val meta = JSONObject(String(metaFile.readBytes(), Charsets.UTF_8))
            val master = unwrapMaster(pin, meta) ?: return null
            val data = JSONObject(String(decrypt(dataFile.readBytes(), master), Charsets.UTF_8)).toVaultData()
            VaultSession(master, metaFile == decoyMeta) to data
        } catch (_: Throwable) { null }
    }

    private fun unwrapMaster(pin: String, meta: JSONObject): ByteArray? {
        return try {
            val salt = Base64.decode(meta.getString("salt"), Base64.DEFAULT)
            val nonce = Base64.decode(meta.getString("nonce"), Base64.DEFAULT)
            val wrapped = Base64.decode(meta.getString("wrapped"), Base64.DEFAULT)
            val key = deriveKey(pin, salt)
            Cipher.getInstance("AES/GCM/NoPadding").run {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, nonce))
                doFinal(wrapped)
            }
        } catch (_: Throwable) { null }
    }

    private fun writeVault(metaFile: File, dataFile: File, pin: String, master: ByteArray, data: VaultData) {
        atomicWrite(metaFile, createMeta(pin, master))
        atomicWrite(dataFile, encrypt(data.toJson().toString().toByteArray(Charsets.UTF_8), master))
    }

    private fun createMeta(pin: String, master: ByteArray): ByteArray {
        val salt = randomBytes(16)
        val nonce = randomBytes(12)
        val wrapperCipher = Cipher.getInstance("AES/GCM/NoPadding")
        wrapperCipher.init(Cipher.ENCRYPT_MODE, deriveKey(pin, salt), GCMParameterSpec(128, nonce))
        val wrapped = wrapperCipher.doFinal(master)
        return JSONObject()
            .put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .put("nonce", Base64.encodeToString(nonce, Base64.NO_WRAP))
            .put("wrapped", Base64.encodeToString(wrapped, Base64.NO_WRAP))
            .toString().toByteArray(Charsets.UTF_8)
    }

    private fun deriveKey(pin: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 310_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    private fun encrypt(plain: ByteArray, keyBytes: ByteArray): ByteArray {
        val nonce = randomBytes(12)
        val key = SecretKeySpec(keyBytes, "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, nonce))
        return nonce + cipher.doFinal(plain)
    }

    private fun decrypt(payload: ByteArray, keyBytes: ByteArray): ByteArray {
        require(payload.size > 12) { "Encrypted vault data is incomplete" }
        val nonce = payload.copyOfRange(0, 12)
        val ciphertext = payload.copyOfRange(12, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, nonce))
        return cipher.doFinal(ciphertext)
    }

    private fun randomBytes(length: Int) = ByteArray(length).also { SecureRandom().nextBytes(it) }

    private fun atomicWrite(file: File, bytes: ByteArray) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        FileOutputStream(tmp).use { out -> out.write(bytes); out.fd.sync() }
        if (!tmp.renameTo(file)) {
            file.delete()
            check(tmp.renameTo(file)) { "Couldn't safely save vault data" }
        }
    }
}
