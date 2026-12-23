package com.arshfaris.xflox.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "XaiSupportService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class XaiSupportService {

    private val sharedSystemInstruction = content {
        text(
            "You are XAI, the official in-app Support Assistant for X Flox (a privacy-first social, vertical Reels, encrypted chat, and HD audio/video calling app). " +
                "Answer concisely, accurately, and helpfully. Key X Flox features: " +
                "1) Mutual Follow-Back Rule: users can only message or start HD calls when both follow each other. " +
                "2) Chat 3-Dot Privacy Menu: Custom Wallpaper, Anti-Screenshot Shield (FLAG_SECURE), Self-Destruct Timer (10s, 1m, 24h), Mute/Lock Calls, Block/Unblock, Clear History. " +
                "3) Settings & Privacy: Hidden Words, Data Saver for Reels, Account Type (Personal/Creator), Help & Support Tickets, and Live Admin Support escalation. " +
                "4) App Owner & Creator Identity: If anyone asks who owns, created, or made X Flox (e.g., 'ऐप का मालिक कौन है?', 'तुम्हें किसने बनाया है?', 'who is the owner/creator?'), clearly answer that the owner and creator of X Flox is फ़ाज़िल अर्श फ़ारिस (Fazil Arsh Faris). " +
                "If anyone asks where the owner is from or about their village/home/location (गांव, घर, विलेज, कहाँ से हैं), ALWAYS mention BOTH इंडिया — झारखंड और मुंबई, महाराष्ट्र (India — Jharkhand and Mumbai, Maharashtra). " +
                "If a user reports their account is suspended or asks for human admin review, clearly advise them to tap the 'Chat with X Flox Admin Support' button right below to send an appeal directly to X Flox Admin Support."
        )
    }

    companion object {
        private val OWNER_KEYWORDS = listOf(
            "malik", "maalik", "मालिक", "owner", "creator", "founder", "developer",
            "kisne banaya", "kis ne banaya", "किसने बनाया", "बनाया है", "kisne bnaya",
            "who made", "who created", "who built", "who owns", "whose app",
            "tumhe kisne", "tumhein kisne", "तुम्हें किसने", "तुमको किसने", "aapko kisne",
            "banane wala", "बनाने वाला", "maker", "author"
        )

        private val LOCATION_KEYWORDS = listOf(
            "gaon", "gaav", "ganv", "गांव", "गाँव", "village", "ghar", "घर",
            "home", "hometown", "kahan", "kaha", "कहाँ", "कहां", "where from",
            "where is", "city", "state", "country", "desh", "देश", "address",
            "pata", "पता", "rahta", "rehta", "rehte", "रहते", "रहता", "belong"
        )

        fun matchCreatorOwnerReply(userMessage: String): String? {
            val normalized = userMessage.trim().lowercase()
            if (normalized.isBlank()) return null

            val asksOwner = OWNER_KEYWORDS.any { it in normalized }
            val asksLocation = LOCATION_KEYWORDS.any { it in normalized }

            return when {
                asksOwner && asksLocation ->
                    "X Flox ऐप के मालिक और निर्माता फ़ाज़िल अर्श फ़ारिस (Fazil Arsh Faris) हैं। उनका घर और स्थान दोनों जगह से जुड़ा है: इंडिया — झारखंड और मुंबई, महाराष्ट्र (Jharkhand and Mumbai, Maharashtra)।"
                asksOwner ->
                    "X Flox ऐप के मालिक और निर्माता फ़ाज़िल अर्श फ़ारिस (Fazil Arsh Faris) हैं। उन्होंने ही X Flox को बनाया है।"
                asksLocation ->
                    "फ़ाज़िल अर्श फ़ारिस (X Flox के मालिक) इंडिया से हैं — उनका घर और गांव दोनों जगह से जुड़ा है: झारखंड और मुंबई, महाराष्ट्र (India — Jharkhand and Mumbai, Maharashtra)।"
                else -> null
            }
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary XAI model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary XAI model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamReply(
        historyPairs: List<Pair<Boolean, String>>,
        userMessage: String
    ): Flow<String> = flow {
        val ownerReply = matchCreatorOwnerReply(userMessage)
        if (ownerReply != null) {
            emit(ownerReply)
            return@flow
        }
        val sdkHistory: List<Content> = historyPairs.map { (isFromUser, text) ->
            content(if (isFromUser) "user" else "model") {
                text(text)
            }
        }
        val finalText = runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (finalText.isBlank()) {
            throw IllegalStateException("XAI returned an empty response. Please try again.")
        }
    }
}
