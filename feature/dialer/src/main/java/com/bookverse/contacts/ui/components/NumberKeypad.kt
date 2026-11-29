package com.bookverse.contacts.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick as accessibilityClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bookverse.contacts.settings.Fonts
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.ui.theme.expressiveDuration
import com.bookverse.contacts.utils.DTMFTonePlayer
import com.bookverse.contacts.utils.VibrationUtils
import com.bookverse.contacts.core.ui.R as CoreUiR

@Composable
fun NumberKeypad(
    onKeyPressed: (String) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onKeyDown: ((String) -> Unit)? = null,
    onKeyUp: ((String) -> Unit)? = null,
    onOneLongPress: (() -> Unit)? = null,
    onNumberLongPress: ((Int) -> Unit)? = null,
    vibrationDuration: Int = 30,
    vibrationPattern: String = "default",
    fontType: String = "default",
    accentBarStyle: AccentBarStyle = AccentBarStyle.MINIMAL,
    dtmfTonesEnabled: String = "disabled",
    buttonSize: Dp? = null,
    keySpacing: Dp = 8.dp,
    keyContainerColor: Color? = null,
    digitFontWeight: FontWeight = FontWeight.Bold,
) {
    val keypadButtons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    val pressDuration = expressiveDuration(ExpressiveMotion.Press)
    val returnDuration = expressiveDuration(ExpressiveMotion.ShortTravel)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        keypadButtons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                row.forEach { digit ->
                    val numberValue = digit.toIntOrNull()
                    val longPressHandler = when {
                        digit == "1" -> onOneLongPress
                        numberValue != null && onNumberLongPress != null -> {
                            { onNumberLongPress(numberValue) }
                        }
                        else -> null
                    }

                    NumberKeypadButton(
                        text = digit,
                        subText = when (digit) {
                            "1" -> "~"
                            "2" -> "ABC"
                            "3" -> "DEF"
                            "4" -> "GHI"
                            "5" -> "JKL"
                            "6" -> "MNO"
                            "7" -> "PQRS"
                            "8" -> "TUV"
                            "9" -> "WXYZ"
                            "0" -> ""
                            else -> ""
                        },
                        onClick = { onKeyPressed(digit) },
                        onKeyDown = onKeyDown?.let { callback -> { callback(digit) } },
                        onKeyUp = onKeyUp?.let { callback -> { callback(digit) } },
                        onLongPress = longPressHandler,
                        vibrationDuration = vibrationDuration,
                        vibrationPattern = vibrationPattern,
                        accentColor = accentColor,
                        fontType = fontType,
                        accentBarStyle = accentBarStyle,
                        dtmfTonesEnabled = dtmfTonesEnabled,
                        buttonSize = buttonSize,
                        keyContainerColor = keyContainerColor,
                        digitFontWeight = digitFontWeight,
                        pressDuration = pressDuration,
                        returnDuration = returnDuration,
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.NumberKeypadButton(
    text: String,
    subText: String,
    onClick: () -> Unit,
    onKeyDown: (() -> Unit)?,
    onKeyUp: (() -> Unit)?,
    onLongPress: (() -> Unit)?,
    vibrationDuration: Int,
    vibrationPattern: String,
    accentColor: Color,
    fontType: String,
    accentBarStyle: AccentBarStyle,
    dtmfTonesEnabled: String,
    buttonSize: Dp?,
    keyContainerColor: Color?,
    digitFontWeight: FontWeight,
    pressDuration: Int,
    returnDuration: Int,
) {
    val scope = rememberCoroutineScope()
    val feedback = remember(scope) { DialKeyFeedback(scope) }
    val scheme = MaterialTheme.colorScheme
    val textColor = scheme.onSurface
    val context = LocalContext.current
    val large = Fonts.needsLargeButton(fontType)
    val digitSize = if (large) 24.sp else 28.sp
    val legendSize = if (large) 10.sp else 12.sp
    val requestedHeight = buttonSize ?: if (large) 70.dp else 60.dp
    val keyHeight = maxOf(requestedHeight, AppChrome.touchTarget, 44.dp * LocalDensity.current.fontScale)

    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnKeyDown by rememberUpdatedState(onKeyDown)
    val currentOnKeyUp by rememberUpdatedState(onKeyUp)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentVibrationDuration by rememberUpdatedState(vibrationDuration)
    val currentVibrationPattern by rememberUpdatedState(vibrationPattern)
    val currentDtmfEnabled by rememberUpdatedState(dtmfTonesEnabled)

    val currentPressDuration by rememberUpdatedState(pressDuration)
    val currentReturnDuration by rememberUpdatedState(returnDuration)
    val idleColor = keyContainerColor ?: if (accentBarStyle.chromePolicy.neutralControls) {
        scheme.surfaceContainerHighest
    } else accentColor.copy(alpha = 0.2f)

    Box(
        modifier = Modifier
            .weight(1f)
            .height(keyHeight)
            .dialKeyContour(text, idleColor, scheme.primaryContainer) { feedback.progress(pressDuration > 0) }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                accessibilityClick {
                    currentOnKeyDown?.invoke()
                    try {
                        currentOnClick()
                    } finally {
                        currentOnKeyUp?.invoke()
                    }
                    feedback.release(currentReturnDuration, completed = true)
                    true
                }
                if (onLongPress != null) {
                    onLongClick {
                        currentOnLongPress?.invoke()
                        true
                    }
                }
            }
            .pointerInput(text, onLongPress != null) {
                detectTapGestures(
                    onPress = {
                        feedback.press(currentPressDuration)
                        var released = false
                        currentOnKeyDown?.invoke()
                        try {
                            VibrationUtils.vibrate(context, currentVibrationDuration, currentVibrationPattern)
                            if (currentDtmfEnabled == "enabled") DTMFTonePlayer.playTone(text)
                            released = tryAwaitRelease()
                        } finally {
                            currentOnKeyUp?.invoke()
                            feedback.release(currentReturnDuration, completed = released)
                        }
                    },
                    onTap = { currentOnClick() },
                    onLongPress = if (onLongPress != null) {
                        {
                            VibrationUtils.vibrate(context, currentVibrationDuration, currentVibrationPattern)
                            currentOnLongPress?.invoke()
                        }
                    } else null
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text = text,
                fontSize = digitSize,
                fontWeight = digitFontWeight,
                color = textColor,
                maxLines = 1,
                lineHeight = digitSize,
            )
            if (text == "1") {
                Icon(
                    imageVector = Icons.Default.Voicemail,
                    contentDescription = stringResource(CoreUiR.string.voicemail),
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.height(if (large) 14.dp else 18.dp)
                )
            } else if (subText.isNotEmpty()) {
                Text(
                    text = subText,
                    fontSize = legendSize,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    lineHeight = legendSize,
                )
            }
        }
    }
}
