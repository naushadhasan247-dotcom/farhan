package com.arshfaris.xflox.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.xfloxSessionDataStore by preferencesDataStore(name = "xflox_secure_sessions")

const val MAX_SAVED_ACCOUNTS: Int = 5

data class SavedAccountEntry(
    val session: AuthSession,
    val unreadCount: Int = 0
)

object SavedAccountsPolicy {
    fun canAddAccount(accounts: List<SavedAccountEntry>): Boolean =
        accounts.size < MAX_SAVED_ACCOUNTS
}

/**
 * Hardware-backed AES-GCM encrypted DataStore for the active AuthSession
 * plus up to 5 saved accounts for quick switching.
 */
class SessionStore(context: Context) {
    private val appContext = context.applicationContext

    private val activeKey = stringPreferencesKey("active_auth_session_v1")
    private val savedListKey = stringPreferencesKey("saved_auth_sessions_v1")
    private val unreadMapKey = stringPreferencesKey("saved_auth_unread_v1")

    private val _sessionFlow = MutableStateFlow<AuthSession?>(null)
    val sessionFlow: StateFlow<AuthSession?> = _sessionFlow.asStateFlow()

    val savedAccountsFlow: Flow<List<AuthSession>> = appContext.xfloxSessionDataStore.data.map { prefs ->
        val enc = prefs[savedListKey].orEmpty()
        decodeList(enc)
    }

    suspend fun loadActiveSession(): AuthSession? {
        val prefs = runCatching { appContext.xfloxSessionDataStore.data.first() }.getOrNull()
        val enc = prefs?.get(activeKey).orEmpty()
        val session = decodeSession(enc)
        _sessionFlow.value = session
        return session
    }

    suspend fun saveSession(session: AuthSession) {
        if (!session.isValid) return
        val existingList = runCatching {
            val prefs = appContext.xfloxSessionDataStore.data.first()
            decodeList(prefs[savedListKey].orEmpty())
        }.getOrDefault(emptyList())

        val updatedList = (listOf(session) + existingList.filterNot {
            it.userId == session.userId || (session.email.isNotBlank() && it.email.equals(session.email, ignoreCase = true))
        }).take(MAX_SAVED_ACCOUNTS)

        val encActive = encrypt(encodeSession(session).toString())
        val encList = encrypt(encodeSessionList(updatedList))
        appContext.xfloxSessionDataStore.edit { prefs ->
            prefs[activeKey] = encActive
            prefs[savedListKey] = encList
        }
        _sessionFlow.value = session
    }

    suspend fun clearActiveSession() {
        appContext.xfloxSessionDataStore.edit { prefs ->
            prefs.remove(activeKey)
        }
        _sessionFlow.value = null
    }

    suspend fun removeSavedAccount(userId: String) {
        val prefs = runCatching { appContext.xfloxSessionDataStore.data.first() }.getOrNull() ?: return
        val updated = decodeList(prefs[savedListKey].orEmpty()).filterNot { it.userId == userId }
        val active = decodeSession(prefs[activeKey].orEmpty())
        appContext.xfloxSessionDataStore.edit { editPrefs ->
            editPrefs[savedListKey] = encrypt(encodeSessionList(updated))
            if (active?.userId == userId) {
                editPrefs.remove(activeKey)
                _sessionFlow.value = null
            }
        }
    }

    suspend fun clearAll() {
        appContext.xfloxSessionDataStore.edit { it.clear() }
        _sessionFlow.value = null
    }

    fun currentSessionOrNull(): AuthSession? = _sessionFlow.value

    suspend fun loadSavedAccounts(): List<SavedAccountEntry> {
        val prefs = runCatching { appContext.xfloxSessionDataStore.data.first() }.getOrNull()
            ?: return emptyList()
        val sessions = decodeList(prefs[savedListKey].orEmpty())
        val unreadMap = runCatching {
            val raw = prefs[unreadMapKey].orEmpty()
            if (raw.isBlank()) {
                emptyMap()
            } else {
                val obj = JSONObject(raw)
                buildMap<String, Int> {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        put(k, obj.optInt(k, 0))
                    }
                }
            }
        }.getOrDefault(emptyMap())
        return sessions.map { SavedAccountEntry(session = it, unreadCount = unreadMap[it.userId] ?: 0) }
    }

    suspend fun updateUnreadCounts(unreadMap: Map<String, Int>) {
        if (unreadMap.isEmpty()) return
        val obj = JSONObject()
        unreadMap.forEach { (k, v) -> obj.put(k, v) }
        appContext.xfloxSessionDataStore.edit { prefs ->
            prefs[unreadMapKey] = obj.toString()
        }
    }

    suspend fun updateAccountMetadata(
        userId: String,
        displayName: String,
        username: String,
        photoUrl: String
    ) {
        if (userId.isBlank()) return
        val prefs = runCatching { appContext.xfloxSessionDataStore.data.first() }.getOrNull() ?: return
        val updatedList = decodeList(prefs[savedListKey].orEmpty()).map { s ->
            if (s.userId == userId) {
                s.copy(
                    displayName = displayName.ifBlank { s.displayName },
                    username = username.removePrefix("@").ifBlank { s.username },
                    avatarUrl = photoUrl.ifBlank { s.avatarUrl }
                )
            } else s
        }
        val active = decodeSession(prefs[activeKey].orEmpty())
        val updatedActive = active?.let { s ->
            if (s.userId == userId) {
                s.copy(
                    displayName = displayName.ifBlank { s.displayName },
                    username = username.removePrefix("@").ifBlank { s.username },
                    avatarUrl = photoUrl.ifBlank { s.avatarUrl }
                )
            } else s
        }
        appContext.xfloxSessionDataStore.edit { editPrefs ->
            editPrefs[savedListKey] = encrypt(encodeSessionList(updatedList))
            if (updatedActive != null) {
                editPrefs[activeKey] = encrypt(encodeSession(updatedActive).toString())
                _sessionFlow.value = updatedActive
            }
        }
    }

    private fun decodeSession(encrypted: String): AuthSession? {
        if (encrypted.isBlank()) return null
        return runCatching {
            val plain = decrypt(encrypted) ?: return null
            parseSession(JSONObject(plain)).takeIf { it.isValid }
        }.getOrNull()
    }

    private fun decodeList(encrypted: String): List<AuthSession> {
        if (encrypted.isBlank()) return emptyList()
        return runCatching {
            val plain = decrypt(encrypted) ?: return emptyList()
            val arr = JSONArray(plain)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val session = parseSession(obj)
                    if (session.isValid) add(session)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeSession(s: AuthSession): JSONObject = JSONObject().apply {
        put("userId", s.userId)
        put("email", s.email)
        put("accessToken", s.accessToken)
        put("refreshToken", s.refreshToken)
        put("expiresAtEpochSec", s.expiresAtEpochSec)
        put("displayName", s.displayName)
        put("username", s.username)
        put("xfxId", s.xfxId)
        put("avatarUrl", s.avatarUrl)
        put("faceVerificationUrl", s.faceVerificationUrl)
        put("faceVerified", s.faceVerified)
        put("isVerified", s.isVerified)
        put("requireAdForUsernameChange", s.requireAdForUsernameChange)
        put("lastSignInAtMs", s.lastSignInAtMs)
    }

    private fun encodeSessionList(list: List<AuthSession>): String {
        val arr = JSONArray()
        list.forEach { arr.put(encodeSession(it)) }
        return arr.toString()
    }

    private fun parseSession(obj: JSONObject): AuthSession = AuthSession(
        userId = obj.optString("userId"),
        email = obj.optString("email"),
        accessToken = obj.optString("accessToken"),
        refreshToken = obj.optString("refreshToken"),
        expiresAtEpochSec = obj.optLong("expiresAtEpochSec", Long.MAX_VALUE),
        displayName = obj.optString("displayName"),
        username = obj.optString("username"),
        xfxId = obj.optString("xfxId"),
        avatarUrl = obj.optString("avatarUrl"),
        faceVerificationUrl = obj.optString("faceVerificationUrl"),
        faceVerified = obj.optBoolean("faceVerified", false),
        isVerified = obj.optBoolean("isVerified", false),
        requireAdForUsernameChange = obj.optBoolean("requireAdForUsernameChange", false),
        lastSignInAtMs = obj.optLong("lastSignInAtMs", System.currentTimeMillis())
    )

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        keyGen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return keyGen.generateKey()
    }

    private fun encrypt(plainText: String): String = runCatching {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ct = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(1 + iv.size + ct.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(ct, 0, combined, 1 + iv.size, ct.size)
        Base64.encodeToString(combined, Base64.NO_WRAP)
    }.getOrElse {
        Base64.encodeToString(plainText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? = runCatching {
        val raw = Base64.decode(encoded, Base64.NO_WRAP)
        val ivLen = raw[0].toInt() and 0xFF
        if (ivLen in 12..16 && raw.size > 1 + ivLen) {
            val iv = raw.copyOfRange(1, 1 + ivLen)
            val ct = raw.copyOfRange(1 + ivLen, raw.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        } else {
            String(raw, Charsets.UTF_8)
        }
    }.getOrNull()

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "xflox_session_aes_gcm_key_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
