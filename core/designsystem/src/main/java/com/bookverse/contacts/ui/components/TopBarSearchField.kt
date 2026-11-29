package com.bookverse.contacts.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SearchX

@Composable
fun TopBarSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    focusRequester: FocusRequester = remember { FocusRequester() },
    onClose: () -> Unit,
    clearContentDescription: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Lucide.Search,
    leadingContentDescription: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Search),
    requestFocusOnShow: Boolean = false,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val scheme = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyLarge
    var focused by remember { mutableStateOf(false) }
    HeaderSearchBar(modifier, focused = focused) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = style.copy(color = scheme.onSurface),
            cursorBrush = SolidColor(scheme.primary),
            keyboardOptions = keyboardOptions,
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.focusRequester(focusRequester)
                .semantics { contentDescription = leadingContentDescription ?: placeholder },
            decorationBox = { inner ->
                HeaderSearchRow(
                    icon = leadingIcon,
                    trailing = {
                        IconButton(onClick = { if (value.isNotEmpty()) onValueChange("") else onClose() }) {
                            Icon(Lucide.SearchX, clearContentDescription, tint = scheme.onSurfaceVariant)
                        }
                    },
                ) {
                    if (value.isEmpty()) DockText(
                        placeholder, style = style, color = scheme.onSurfaceVariant,
                    )
                    inner()
                }
            },
        )
    }
    if (requestFocusOnShow) LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
}
