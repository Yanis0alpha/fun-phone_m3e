package com.bookverse.contacts.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.utils.ContactDisplay
import com.bookverse.contacts.utils.contactAvatarLabel
import com.bookverse.contacts.utils.phoneOptionKey

val Contact.appearanceKey: String
    get() = id.ifBlank { phones.firstOrNull { it.number.isNotBlank() }?.number?.phoneOptionKey() ?: name }

@Composable
fun ExpressiveContactAvatar(
    contact: Contact,
    loadPhoto: suspend (Uri) -> Bitmap?,
    modifier: Modifier = Modifier,
    initialsStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val uri = contact.photoUri
    val photo = if (uri == null) null else key(uri) {
        produceState<Bitmap?>(null) { value = loadPhoto(uri) }.value
    }
    val saved = contact.id.isNotBlank()
    val fill = if (saved) {
        remember(contact.name) { ContactDisplay.getRandomColor(contact.name) }
    } else MaterialTheme.colorScheme.surfaceContainerHighest
    Box(
        modifier.clip(expressiveShape(contact.appearanceKey)).background(fill).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        when {
            photo != null -> Image(photo.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            saved -> ContactAvatarText(
                text = contact.name.contactAvatarLabel(),
                color = if (fill.luminance() > 0.179f) Color.Black else Color.White,
                style = initialsStyle,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(3.dp),
            )
            else -> Icon(Icons.Default.Person, null, Modifier.fillMaxSize(0.55f), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
