package com.zuno.brawl

import android.content.Context

/**
 * Persists local-only practice settings.
 *
 * These options are deliberately scoped to Zuno Brawl's own offline training
 * prototype. They are not injected into or applied to any third-party game.
 */
internal object ModConfigStore {
    private const val PREFS = "zuno_practice_mod_config"

    private const val AUTO_AIM = "practice_auto_aim"
    private const val HITBOXES = "visual_hitboxes"
    private const val INVULNERABLE = "practice_invulnerable"
    private const val FPS = "visual_fps"
    private const val BOT_DIFFICULTY = "bot_difficulty"
    private const val ALT_SKIN = "alternate_training_skin"

    fun load(context: Context): ModSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ModSettings(
            autoAim = prefs.getBoolean(AUTO_AIM, true),
            showHitboxes = prefs.getBoolean(HITBOXES, false),
            trainingInvulnerable = prefs.getBoolean(INVULNERABLE, false),
            showFps = prefs.getBoolean(FPS, true),
            botDifficulty = prefs.getFloat(BOT_DIFFICULTY, 1f).coerceIn(0.5f, 1.8f),
            alternateSkin = prefs.getBoolean(ALT_SKIN, false)
        )
    }

    fun save(context: Context, settings: ModSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(AUTO_AIM, settings.autoAim)
            .putBoolean(HITBOXES, settings.showHitboxes)
            .putBoolean(INVULNERABLE, settings.trainingInvulnerable)
            .putBoolean(FPS, settings.showFps)
            .putFloat(BOT_DIFFICULTY, settings.botDifficulty.coerceIn(0.5f, 1.8f))
            .putBoolean(ALT_SKIN, settings.alternateSkin)
            .apply()
    }

    fun reset(context: Context): ModSettings {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        return ModSettings()
    }
}
