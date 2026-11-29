package com.bookverse.contacts.settings

import com.bookverse.contacts.data.model.AppSettingsBackup
import com.bookverse.contacts.data.model.ToolsOrderConfig
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceBackupTest {
    @Test
    fun everyStyleAndNewSeedSurvivesExportAndImport() {
        AccentBarStyle.entries.forEach { style ->
            listOf("sage", "petrol", "terracotta", "mauve", "sand", "graphite").forEach { seed ->
                val original = backup().copy(accentBarStyle = style.name, accentColorName = seed)
                assertEquals(original, AppSettingsBackup.fromJson(original.toJson()))
            }
        }
    }

    @Test
    fun wallpaperColorsAndOpticsRoundTripWithoutReplacingTheSavedManualSeed() {
        val original = backup().copy(wallpaperColors = true, glassEngine = "LIQUID", glassCardPercent = 35,
            glassSurfacePercent = 85, glassCardBlur = false, glassEffects = "ON")
        assertEquals(original, AppSettingsBackup.fromJson(original.toJson()))
    }

    @Test
    fun customSeedAndDarkVariantArePreserved() {
        val original = backup().copy(accentColorName = "custom", customAccentColor = "12345678", darkModeStyle = "DIM")
        assertEquals(original, AppSettingsBackup.fromJson(original.toJson()))
    }

    @Test
    fun oldBackupsKeepTheirExplicitStyleAndDefaultMissingDarkVariant() {
        val json = JsonParser.parseString(backup().copy(accentBarStyle = "MINIMAL").toJson()).asJsonObject
        json.remove("darkModeStyle")
        json.remove("customAccentColor")
        json.addProperty("backupVersion", 3)
        listOf("wallpaperColors", "glassEngine", "glassEffects", "glassSurfacePercent", "glassCardPercent", "glassCardBlur").forEach(json::remove)
        val imported = AppSettingsBackup.fromJson(json.toString())
        assertEquals("AMOLED", imported?.darkModeStyle)
        assertEquals("MINIMAL", imported?.accentBarStyle)
        assertEquals(false, imported?.wallpaperColors)
        assertEquals(null, imported?.glassEngine)
        assertEquals(null, imported?.glassCardPercent)
    }

    private fun backup() = AppSettingsBackup(
        accentColorName = "sage", fontType = "manrope", animationSpeed = "NORMAL",
        vibrationDuration = 50, vibrationPattern = "simple", themeMode = "LIGHT",
        transitionType = "SLIDE", defaultDialerConsent = false, passwordManagerEnabled = true,
        sensitiveSectionsLockEnabled = false, defaultContactAccount = "local", favoritesColumns = 2,
        favoritesSortOrder = "ALPHABETICAL", favoritesCustomOrder = emptyList(),
        accentBarStyle = "MODERN", appLanguage = "system", expenseCurrency = "COP",
        toolsOrder = ToolsOrderConfig.default(), startupScreen = "contacts",
    )
}
