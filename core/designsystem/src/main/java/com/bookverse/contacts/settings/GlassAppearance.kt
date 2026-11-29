package com.bookverse.contacts.settings

data class GlassAppearance(
    val surfacePercent: Int = DefaultPercent,
    val cardPercent: Int = DefaultPercent,
    val blurCards: Boolean = true,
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
