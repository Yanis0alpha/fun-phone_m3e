package com.bookverse.contacts.settings

enum class GlassEngine {
    TEXTURE, PLATFORM, HAZE, LIQUID;

    fun effective(sdk: Int, fullQuality: Boolean) = when {
        this == LIQUID && (sdk < 33 || !fullQuality) -> HAZE
        this == TEXTURE && sdk < 33 -> PLATFORM
        else -> this
    }

    companion object {
        fun fromName(name: String?) = entries.firstOrNull { it.name == name } ?: HAZE
    }
}

data class GlassAppearance(
    val surfacePercent: Int = DefaultPercent,
    val cardPercent: Int = DefaultPercent,
    val blurCards: Boolean = true,
    val engine: GlassEngine = GlassEngine.HAZE,
) {
    val surfaceAlpha: Float get() = normalize(surfacePercent) / 100f
    val cardAlpha: Float get() = normalize(cardPercent) / 100f

    companion object {
        const val MinPercent = 30
        const val MaxPercent = 95
        const val DefaultPercent = 60
        const val Step = 5
        const val SliderSteps = (MaxPercent - MinPercent) / Step - 1

        fun normalize(value: Int): Int = ((value.coerceIn(MinPercent, MaxPercent) + Step / 2) / Step) * Step
    }
}
