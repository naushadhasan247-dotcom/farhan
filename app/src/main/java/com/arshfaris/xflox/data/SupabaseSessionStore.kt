package com.arshfaris.xflox.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arshfaris.xflox.security.VaultCryptoHelper
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject

private val Context.supabaseSessionDataStore by preferencesDataStore(name = "xflox_supabase_auth_session")

const val MAX_SAVED_ACCOUNTS = 5

data class SavedAccountEntry(
    val session: SupabaseSession,
    val unreadCount: Int = 0,
    val lastActiveAt: Long = 0L
)

object SavedAccountsPolicy {
    fun upsertAccount(
        existing: List<SavedAccountEntry>,
        session: SupabaseSession,
        unreadCount: Int? = null,
        nowMs: Long = System.currentTimeMillis(),
        maxAccounts: Int = MAX_SAVED_ACCOUNTS
    ): List<SavedAccountEntry> {
        if (session.userId.isBlank() || session.accessToken.isBlank()) return existing
        val previous = existing.firstOrNull { it.session.userId == session.userId }
        val updatedEntry = SavedAccountEntry(
            session = session,
            unreadCount = unreadCount ?: previous?.unreadCount ?: 0,
            lastActiveAt = nowMs
        )
        val filtered = existing.filterNot { it.session.userId == session.userId }
        return (listOf(updatedEntry) + filtered)
            .sortedByDescending { it.lastActiveAt }
            .take(maxAccounts.coerceAtLeast(1))
    }

    fun canAddAccount(existing: List<SavedAccountEntry>, userId: String? = null): Boolean {
        if (!userId.isNullOrBlank() && existing.any { it.session.userId == userId }) return true
        return existing.size < MAX_SAVED_ACCOUNTS
    }
}

/**
 * Persists the active Supabase Auth session AND up to 5 saved accounts for instant
 * Instagram-style multi-account switching, all encrypted at rest via Android Keystore AES-GCM.
 */
class SupabaseSessionStore(private val context: Context) {

    private companion object {
        val KEY_ENCRYPTED_SESSION = stringPreferencesKey("encrypted_session_blob")
        val KEY_ENCRYPTED_ACCOUNTS = stringPreferencesKey("encrypted_saved_accounts_blob")
        const val CRYPTO_SCOPE = "supabase_auth_session"
        const val ACCOUNTS_CRYPTO_SCOPE = "supabase_saved_accounts"
    }

    suspend fun saveSession(session: SupabaseSession) {
        if (session.accessToken.isBlank() || session.userId.isBlank()) return
        val json = sessionToJson(session).toString()

        val encrypted = runCatching {
            VaultCryptoHelper.encryptBlob(json, CRYPTO_SCOPE)
        }.getOrNull() ?: return

        val currentAccounts = loadSavedAccounts()
        val updatedAccounts = SavedAccountsPolicy.upsertAccount(
            existing = currentAccounts,
            session = session
        )
        val encryptedAccounts = encryptAccountsList(updatedAccounts)

        context.supabaseSessionDataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_SESSION] = encrypted
            if (!encryptedAccounts.isNullOrBlank()) {
                prefs[KEY_ENCRYPTED_ACCOUNTS] = encryptedAccounts
            }
        }
    }

    suspend fun loadSession(): SupabaseSession? {
        val encrypted = runCatching {
            context.supabaseSessionDataStore.data.firstOrNull()?.get(KEY_ENCRYPTED_SESSION)
        }.getOrNull() ?: return null
        if (encrypted.isBlank()) return null

        val plain = VaultCryptoHelper.decryptBlob(encrypted, CRYPTO_SCOPE) ?: return null
        return runCatching {
            jsonToSession(JSONObject(plain))
        }.getOrNull()
    }

    suspend fun clearSession() {
        runCatching {
            context.supabaseSessionDataStore.edit { prefs ->
                prefs.remove(KEY_ENCRYPTED_SESSION)
            }
        }
    }

    suspend fun loadSavedAccounts(): List<SavedAccountEntry> {
        val prefs = runCatching {
            context.supabaseSessionDataStore.data.firstOrNull()
        }.getOrNull() ?: return emptyList()

        val encryptedAccounts = prefs[KEY_ENCRYPTED_ACCOUNTS]
        val decoded = if (!encryptedAccounts.isNullOrBlank()) {
            val plain = VaultCryptoHelper.decryptBlob(encryptedAccounts, ACCOUNTS_CRYPTO_SCOPE)
            if (!plain.isNullOrBlank()) {
                runCatching {
                    val arr = JSONArray(plain)
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val sessionObj = obj.optJSONObject("session") ?: obj
                            val sess = jsonToSession(sessionObj) ?: continue
                            add(
                                SavedAccountEntry(
                                    session = sess,
                                    unreadCount = obj.optInt("unreadCount", 0).coerceAtLeast(0),
                                    lastActiveAt = obj.optLong("lastActiveAt", 0L)
                                )
                            )
                        }
                    }
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }
        } else {
            emptyList()
        }

        if (decoded.isNotEmpty()) {
            return decoded.sortedByDescending { it.lastActiveAt }.take(MAX_SAVED_ACCOUNTS)
        }

        // Migrate active session into list on first read if saved accounts list is empty
        val active = loadSession() ?: return emptyList()
        return listOf(
            SavedAccountEntry(
                session = active,
                unreadCount = 0,
                lastActiveAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveAccountEntry(session: SupabaseSession, unreadCount: Int = 0) {
        if (session.userId.isBlank() || session.accessToken.isBlank()) return
        val existing = loadSavedAccounts()
        val updated = SavedAccountsPolicy.upsertAccount(
            existing = existing,
            session = session,
            unreadCount = unreadCount
        )
        val encrypted = encryptAccountsList(updated) ?: return
        runCatching {
            context.supabaseSessionDataStore.edit { prefs ->
                prefs[KEY_ENCRYPTED_ACCOUNTS] = encrypted
            }
        }
    }

    suspend fun updateAccountMetadata(
        userId: String,
        fullName: String,
        username: String,
        avatarUrl: String
    ) {
        val cleanUid = userId.trim()
        if (cleanUid.isBlank()) return
        val cleanName = fullName.trim()
        val cleanHandle = username.trim().removePrefix("@").lowercase()
        val cleanAvatar = avatarUrl.trim()

        val active = loadSession()
        if (active != null && active.userId == cleanUid) {
            val updatedActive = active.copy(
                fullName = cleanName.ifBlank { active.fullName },
                username = cleanHandle.ifBlank { active.username },
                avatarUrl = cleanAvatar.ifBlank { active.avatarUrl },
                hasExplicitUsername = active.hasExplicitUsername || cleanHandle.isNotBlank()
            )
            saveSession(updatedActive)
            return
        }

        val current = loadSavedAccounts()
        val target = current.firstOrNull { it.session.userId == cleanUid } ?: return
        val updatedEntry = target.copy(
            session = target.session.copy(
                fullName = cleanName.ifBlank { target.session.fullName },
                username = cleanHandle.ifBlank { target.session.username },
                avatarUrl = cleanAvatar.ifBlank { target.session.avatarUrl },
                hasExplicitUsername = target.session.hasExplicitUsername || cleanHandle.isNotBlank()
            )
        )
        val merged = current.map { if (it.session.userId == cleanUid) updatedEntry else it }
        val encrypted = encryptAccountsList(merged) ?: return
        runCatching {
            context.supabaseSessionDataStore.edit { prefs ->
                prefs[KEY_ENCRYPTED_ACCOUNTS] = encrypted
            }
        }
    }

    suspend fun updateUnreadCounts(countsByUserId: Map<String, Int>) {
        if (countsByUserId.isEmpty()) return
        val current = loadSavedAccounts()
        if (current.isEmpty()) return
        var changed = false
        val updated = current.map { entry ->
            val nextCount = countsByUserId[entry.session.userId]
            if (nextCount != null && nextCount != entry.unreadCount) {
                changed = true
                entry.copy(unreadCount = nextCount.coerceAtLeast(0))
            } else {
                entry
            }
        }
        if (!changed) return
        val encrypted = encryptAccountsList(updated) ?: return
        runCatching {
            context.supabaseSessionDataStore.edit { prefs ->
                prefs[KEY_ENCRYPTED_ACCOUNTS] = encrypted
            }
        }
    }

    suspend fun removeSavedAccount(userId: String) {
        val cleanUid = userId.trim()
        if (cleanUid.isBlank()) return
        val remaining = loadSavedAccounts().filterNot { it.session.userId == cleanUid }
        val encrypted = encryptAccountsList(remaining)
        val active = loadSession()
        runCatching {
            context.supabaseSessionDataStore.edit { prefs ->
                if (active?.userId == cleanUid) {
                    prefs.remove(KEY_ENCRYPTED_SESSION)
                }
                if (remaining.isEmpty() || encrypted.isNullOrBlank()) {
                    prefs.remove(KEY_ENCRYPTED_ACCOUNTS)
                } else {
                    prefs[KEY_ENCRYPTED_ACCOUNTS] = encrypted
                }
            }
        }
    }

    private fun encryptAccountsList(accounts: List<SavedAccountEntry>): String? {
        val arr = JSONArray()
        accounts.take(MAX_SAVED_ACCOUNTS).forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("session", sessionToJson(entry.session))
                    put("unreadCount", entry.unreadCount.coerceAtLeast(0))
                    put("lastActiveAt", entry.lastActiveAt)
                }
            )
        }
        return runCatching {
            VaultCryptoHelper.encryptBlob(arr.toString(), ACCOUNTS_CRYPTO_SCOPE)
        }.getOrNull()
    }

    private fun sessionToJson(session: SupabaseSession): JSONObject = JSONObject().apply {
        put("userId", session.userId)
        put("email", session.email)
        put("fullName", session.fullName)
        put("username", session.username)
        put("accessToken", session.accessToken)
        put("refreshToken", session.refreshToken)
        put("avatarUrl", session.avatarUrl)
        put("emailConfirmed", session.emailConfirmed)
        put("expiresAtEpochSec", session.expiresAtEpochSec)
        put("provider", session.provider)
        put("faceVerified", session.faceVerified)
        put("hasExplicitUsername", session.hasExplicitUsername)
    }

    private fun jsonToSession(json: JSONObject): SupabaseSession? {
        val accessToken = json.optString("accessToken")
        val userId = json.optString("userId")
        if (userId.isBlank() || accessToken.isBlank()) return null
        return SupabaseSession(
            userId = userId,
            email = json.optString("email"),
            fullName = json.optString("fullName"),
            username = json.optString("username"),
            accessToken = accessToken,
            refreshToken = json.optString("refreshToken"),
            avatarUrl = json.optString("avatarUrl"),
            emailConfirmed = json.optBoolean("emailConfirmed", true),
            expiresAtEpochSec = json.optLong("expiresAtEpochSec", 0L),
            provider = json.optString("provider", "email"),
            faceVerified = json.optBoolean("faceVerified", false),
            hasExplicitUsername = json.optBoolean("hasExplicitUsername", true)
        )
    }
}
