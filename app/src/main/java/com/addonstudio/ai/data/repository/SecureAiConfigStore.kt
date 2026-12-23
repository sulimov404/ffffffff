package com.addonstudio.ai.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.addonstudio.ai.domain.model.AiConfig
import com.addonstudio.ai.domain.model.AiRequestStyle

class SecureAiConfigStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            "ai_config_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var config: AiConfig
        get() = AiConfig(
            enabled = preferences.getBoolean(KEY_ENABLED, true),
            endpoint = preferences.getString(KEY_ENDPOINT, AiConfig.DEFAULT_ENDPOINT).orEmpty(),
            model = preferences.getString(KEY_MODEL, AiConfig.DEFAULT_MODEL).orEmpty(),
            apiKey = preferences.getString(KEY_API_KEY, "").orEmpty(),
            timeoutSeconds = preferences.getInt(KEY_TIMEOUT, 60).coerceIn(10, 120),
            requestStyle = runCatching {
                AiRequestStyle.valueOf(
                    preferences.getString(KEY_REQUEST_STYLE, AiRequestStyle.OPENAI_COMPATIBLE.name)
                        .orEmpty()
                )
            }.getOrDefault(AiRequestStyle.OPENAI_COMPATIBLE)
        )
        set(value) {
            preferences.edit()
                .putBoolean(KEY_ENABLED, value.enabled)
                .putString(KEY_ENDPOINT, value.endpoint)
                .putString(KEY_MODEL, value.model)
                .putString(KEY_API_KEY, value.apiKey)
                .putInt(KEY_TIMEOUT, value.timeoutSeconds.coerceIn(10, 120))
                .putString(KEY_REQUEST_STYLE, value.requestStyle.name)
                .apply()
        }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_ENDPOINT = "endpoint"
        const val KEY_MODEL = "model"
        const val KEY_API_KEY = "api_key"
        const val KEY_TIMEOUT = "timeout_seconds"
        const val KEY_REQUEST_STYLE = "request_style"
    }
}
