package com.bookverse.contacts.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.settings.GlassEngine
import com.bookverse.contacts.settings.GlassLevel
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@OptIn(ExperimentalHazeApi::class)
@Composable
internal fun Modifier.backdropFilter(
    source: HazeState?, base: Color, radius: Dp, tint: Float, preparePaper: Boolean = false,
    optics: LiquidGlassShape = LiquidGlassShape.PANEL,
): Modifier {
    val requested = LocalGlassAppearance.current.engine
    val level = LocalGlassLevel.current ?: rememberGlassLevel()
    val engine = requested.effective(Build.VERSION.SDK_INT, level == GlassLevel.FULL)
    val density = LocalDensity.current
    val px = with(density) { radius.toPx() }
    val sampleRadius = when (engine) {
        GlassEngine.HAZE -> radius
        GlassEngine.LIQUID -> radius * 0.48f
        else -> 0.dp
    }
    val style = remember(base, sampleRadius) {
        HazeStyle(backgroundColor = base, tint = HazeTint(Color.Transparent), blurRadius = sampleRadius,
            noiseFactor = 0f, fallbackTint = HazeTint(base))
    }
    val sampling = if (source != null || sampleRadius > 0.dp) Modifier.hazeEffect(source, style) {
        blurEnabled = true
        inputScale = if (sampleRadius > 0.dp) HazeInputScale.Auto else HazeInputScale.None
    } else Modifier
    val filter = when {
        engine == GlassEngine.TEXTURE && px > 0f && Build.VERSION.SDK_INT >= 33 -> Modifier.textureFilter(px)
        engine == GlassEngine.PLATFORM && px > 0f -> {
            val effect = remember(px) { BlurEffect(px, px, TileMode.Clamp) }
            Modifier.graphicsLayer { renderEffect = effect }
        }
        engine == GlassEngine.LIQUID && !preparePaper -> Modifier.glassRefraction(true, optics, with(density) { (if (optics == LiquidGlassShape.SHEET) AppChrome.sheetCorner else AppChrome.groupCorner).toPx() })
        else -> Modifier
    }
    return drawWithContent {
        drawContent()
        if (tint > 0f) drawRect(base.copy(alpha = tint))
    }.then(filter).then(sampling)
}

@RequiresApi(33)
@Composable
private fun Modifier.textureFilter(radius: Float): Modifier {
    val effect = remember(radius) {
        fun pass(dx: Float, dy: Float) = RenderEffect.createRuntimeShaderEffect(
            RuntimeShader(TEXTURE_PASS).apply { setFloatUniform("stepPx", dx, dy) }, "image",
        )
        val step = radius * 0.38f
        RenderEffect.createChainEffect(pass(0f, step), pass(step, 0f)).asComposeRenderEffect()
    }
    return graphicsLayer { renderEffect = effect }
}

private const val TEXTURE_PASS = """
uniform shader image;
uniform float2 stepPx;
half4 main(float2 p) {
    half4 sum = image.eval(p) * 0.2734375;
    sum += (image.eval(p + stepPx) + image.eval(p - stepPx)) * 0.21875;
    sum += (image.eval(p + 2.0 * stepPx) + image.eval(p - 2.0 * stepPx)) * 0.109375;
    sum += (image.eval(p + 3.0 * stepPx) + image.eval(p - 3.0 * stepPx)) * 0.03125;
    sum += (image.eval(p + 4.0 * stepPx) + image.eval(p - 4.0 * stepPx)) * 0.00390625;
    return sum;
}
"""
