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
    private const val SELECTED_BRAWLER = "selected_brawler"
    private const val SELECTED_MODE = "selected_mode"
    private const val SELECTED_MAP = "selected_map"
    private const val PROFILE_NAMES = "saved_practice_profiles"

    fun listProfiles(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(PROFILE_NAMES, emptySet())
            ?.toList()
            ?.sortedBy { it.lowercase() }
            ?: emptyList()
    }

    fun saveProfile(context: Context, rawName: String, settings: ModSettings): Boolean {
        val name = rawName.trim().take(24)
        if (name.isBlank()) return false

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val names = prefs.getStringSet(PROFILE_NAMES, emptySet())?.toMutableSet() ?: mutableSetOf()
        names.add(name)
        prefs.edit()
            .putBoolean(profileKey(name, AUTO_AIM), settings.autoAim)
            .putBoolean(profileKey(name, HITBOXES), settings.showHitboxes)
            .putBoolean(profileKey(name, INVULNERABLE), settings.trainingInvulnerable)
            .putBoolean(profileKey(name, FPS), settings.showFps)
            .putFloat(profileKey(name, BOT_DIFFICULTY), settings.botDifficulty.coerceIn(0.5f, 1.8f))
            .putBoolean(profileKey(name, ALT_SKIN), settings.alternateSkin)
            .putString(profileKey(name, SELECTED_BRAWLER), settings.selectedBrawler)
            .putString(profileKey(name, SELECTED_MODE), settings.selectedMode)
            .putString(profileKey(name, SELECTED_MAP), settings.selectedMap)
            .putStringSet(PROFILE_NAMES, names)
            .apply()
        return true
    }

    fun loadProfile(context: Context, name: String): ModSettings? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (name !in listProfiles(context)) return null
        return ModSettings(
            autoAim = prefs.getBoolean(profileKey(name, AUTO_AIM), true),
            showHitboxes = prefs.getBoolean(profileKey(name, HITBOXES), false),
            trainingInvulnerable = prefs.getBoolean(profileKey(name, INVULNERABLE), false),
            showFps = prefs.getBoolean(profileKey(name, FPS), true),
            botDifficulty = prefs.getFloat(profileKey(name, BOT_DIFFICULTY), 1f).coerceIn(0.5f, 1.8f),
            alternateSkin = prefs.getBoolean(profileKey(name, ALT_SKIN), false),
            selectedBrawler = prefs.getString(profileKey(name, SELECTED_BRAWLER), "nova") ?: "nova",
            selectedMode = prefs.getString(profileKey(name, SELECTED_MODE), "survival") ?: "survival",
            selectedMap = prefs.getString(profileKey(name, SELECTED_MAP), "yard") ?: "yard"
        )
    }

    fun deleteProfile(context: Context, name: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val names = prefs.getStringSet(PROFILE_NAMES, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (!names.remove(name)) return

        prefs.edit()
            .remove(profileKey(name, AUTO_AIM))
            .remove(profileKey(name, HITBOXES))
            .remove(profileKey(name, INVULNERABLE))
            .remove(profileKey(name, FPS))
            .remove(profileKey(name, BOT_DIFFICULTY))
            .remove(profileKey(name, ALT_SKIN))
            .remove(profileKey(name, SELECTED_BRAWLER))
            .remove(profileKey(name, SELECTED_MODE))
            .remove(profileKey(name, SELECTED_MAP))
            .putStringSet(PROFILE_NAMES, names)
            .apply()
    }

    private fun profileKey(name: String, setting: String): String = "profile.$name.$setting"

    fun load(context: Context): ModSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ModSettings(
            autoAim = prefs.getBoolean(AUTO_AIM, true),
            showHitboxes = prefs.getBoolean(HITBOXES, false),
            trainingInvulnerable = prefs.getBoolean(INVULNERABLE, false),
            showFps = prefs.getBoolean(FPS, true),
            botDifficulty = prefs.getFloat(BOT_DIFFICULTY, 1f).coerceIn(0.5f, 1.8f),
            alternateSkin = prefs.getBoolean(ALT_SKIN, false),
            selectedBrawler = prefs.getString(SELECTED_BRAWLER, "nova") ?: "nova",
            selectedMode = prefs.getString(SELECTED_MODE, "survival") ?: "survival",
            selectedMap = prefs.getString(SELECTED_MAP, "yard") ?: "yard"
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
            .putString(SELECTED_BRAWLER, settings.selectedBrawler)
            .putString(SELECTED_MODE, settings.selectedMode)
            .putString(SELECTED_MAP, settings.selectedMap)
            .apply()
    }

    fun reset(context: Context): ModSettings {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(AUTO_AIM)
            .remove(HITBOXES)
            .remove(INVULNERABLE)
            .remove(FPS)
            .remove(BOT_DIFFICULTY)
            .remove(ALT_SKIN)
            .remove(SELECTED_BRAWLER)
            .remove(SELECTED_MODE)
            .remove(SELECTED_MAP)
            .apply()
        return ModSettings()
    }
}
