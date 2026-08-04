package com.djezzy.app.data.local

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.TimeUnit

/**
 * Manages per-service cooldowns so the same service cannot be activated
 * more frequently than [COOLDOWN_MINUTES] minutes.
 */
class CooldownManager(context: Context) {

    companion object {
        private const val PREFS_NAME       = "djezzy_cooldowns"
        private const val COOLDOWN_MINUTES = 12L
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun serviceKey(serviceType: String, offerCode: String? = null): String = when {
        serviceType == "walk_2go"             -> "walk_2go"
        serviceType == "paid_offer" && offerCode != null -> "paid_$offerCode"
        serviceType == "mgm"                  -> "mgm"
        serviceType == "migration"            -> "migration"
        else                                  -> serviceType
    }

    data class CooldownResult(val active: Boolean, val remainingMinutes: Long, val message: String)

    fun check(userId: String, key: String): CooldownResult {
        val savedAt = prefs.getLong("${userId}_$key", 0L)
        if (savedAt == 0L) return CooldownResult(false, 0, "")
        val elapsed = System.currentTimeMillis() - savedAt
        val remaining = TimeUnit.MILLISECONDS.toMinutes(
            TimeUnit.MINUTES.toMillis(COOLDOWN_MINUTES) - elapsed
        )
        return if (remaining > 0) {
            CooldownResult(true, remaining, "⏳ انتظر $remaining دقيقة قبل إعادة تفعيل هذه الخدمة")
        } else {
            CooldownResult(false, 0, "")
        }
    }

    fun set(userId: String, key: String) {
        prefs.edit().putLong("${userId}_$key", System.currentTimeMillis()).apply()
    }

    fun clear(userId: String, key: String? = null) {
        if (key == null) {
            prefs.edit().clear().apply()
        } else {
            prefs.edit().remove("${userId}_$key").apply()
        }
    }
}
