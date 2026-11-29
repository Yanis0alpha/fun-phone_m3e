package com.bookverse.contacts.ui.navigation

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R as CoreUiR
import androidx.test.filters.SdkSuppress
import com.bookverse.contacts.settings.GlassAppearance
import com.bookverse.contacts.settings.GlassEffects
import com.bookverse.contacts.ui.components.LocalAppBackdrop
import com.bookverse.contacts.ui.components.LocalBackdropAllowed
import com.bookverse.contacts.ui.components.appBackdropSource
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import com.bookverse.contacts.ui.theme.LocalGlassEffects
import dev.chrisbanes.haze.HazeState
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactPhone
import com.bookverse.contacts.data.model.ContactUsageStats
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import com.bookverse.contacts.ui.screens.dialer.DialerDirectory
import com.bookverse.contacts.ui.screens.dialer.DialerScreen
import com.bookverse.contacts.utils.PhoneActionLauncher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainDialerSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComposeTestHostActivity>()

    private fun label(id: Int) = compose.onNodeWithText(compose.activity.getString(id))
    private val handle get() = label(R.string.dialer_keypad_title)
    private val keypad get() = compose.onNode(SemanticsMatcher.expectValue(
        SemanticsProperties.PaneTitle, compose.activity.getString(R.string.dialer_keypad_title),
    ))
    private var addedNumber: String? = null

    @Test
    fun sheetRisesFromBelowTheDockAndCoversItUntilCollapsed() {
        showHome()
        val window = compose.onNodeWithTag("window").fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        val grip = handle.fetchSemanticsNode().boundsInRoot
        val available = grip.bottom - window.top
        val peek = (available * 0.10f).coerceAtLeast(with(compose.density) { 48.dp.toPx() })
        val expanded = available * 0.70f
        val travel = expanded - peek
        assertEquals(peek, grip.height, 2f)
        assertEquals(dock.bottom, grip.top, 2f)
        label(CoreUiR.string.call).assertDoesNotExist()
        val contactsCenter = label(NavigationItem.Contacts.titleResId).fetchSemanticsNode().boundsInRoot.center
        val recents = label(NavigationItem.Recents.titleResId)
        recents.performTouchInput { click() }.assertIsSelected()

        handle.performTouchInput { swipe(center, center - Offset(0f, travel)) }
        handle.assertDoesNotExist()
        val bounds = keypad.fetchSemanticsNode().boundsInRoot
        assertEquals(expanded, bounds.height, 2f)
        assertEquals(grip.bottom, bounds.bottom, 2f)
        assertTrue("The expanded sheet must cover the old tab position", bounds.contains(contactsCenter))
        recents.assertDoesNotExist()
        label(NavigationItem.Settings.titleResId).assertDoesNotExist()
        compose.onNodeWithText("2").performScrollTo().assertIsDisplayed().performClick()
        label(R.string.add_contact).performScrollTo().performTouchInput { click() }
        compose.runOnIdle { assertEquals("2", addedNumber) }
        compose.onNodeWithTag("window").performTouchInput { click(contactsCenter - window.topLeft) }

        label(CoreUiR.string.call).performScrollTo().performTouchInput { swipe(center, center + Offset(0f, travel)) }
        keypad.assertDoesNotExist()
        assertEquals(grip, handle.fetchSemanticsNode().boundsInRoot)
        recents.assertIsDisplayed().assertIsSelected()
        label(NavigationItem.Settings.titleResId).assertIsDisplayed()
        label(NavigationItem.Contacts.titleResId).performTouchInput { click() }.assertIsSelected()
    }

    @Test
    fun reversingTheDragRestoresTheGripAndDoesNotActivateCoveredControls() {
        showHome()
        val window = compose.onNodeWithTag("window")
        val bounds = window.fetchSemanticsNode().boundsInRoot
        val grip = handle.fetchSemanticsNode().boundsInRoot
        val start = grip.center - bounds.topLeft
        val lift = Offset(0f, (grip.bottom - bounds.top) * 0.18f)
        window.performTouchInput {
            down(start)
            moveTo(start - lift / 2f, delayMillis = 50)
            moveTo(start - lift, delayMillis = 50)
        }
        label(NavigationItem.Contacts.titleResId).assertDoesNotExist()
        label(CoreUiR.string.call).assertDoesNotExist()
        window.performTouchInput {
            moveTo(start, delayMillis = 150)
            up()
        }
        handle.assertIsDisplayed()
        keypad.assertDoesNotExist()
        label(NavigationItem.Contacts.titleResId).assertIsSelected()
    }

    @Test
    fun handleOpensWithoutAGestureAndBackCollapsesWithoutLosingTheDraft() {
        showHome()
        handle.performClick()
        compose.onNodeWithText("1").performScrollTo().performClick()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        handle.assertIsDisplayed()
        label(R.string.add_contact).assertDoesNotExist()
        handle.performClick()
        label(R.string.add_contact).performScrollTo().performClick()
        compose.runOnIdle { assertEquals("1", addedNumber) }
        label(CoreUiR.string.clear).performScrollTo().performClick()
        label(R.string.add_contact).assertIsNotEnabled()
        handle.assertDoesNotExist()
    }

    @Test
    fun duplicateCheckStillWorksWithoutDisplayingOrFetchingSuggestions() {
        showHome(initialNumber = "42")
        handle.performClick()
        compose.onNodeWithText("Test Contact").assertDoesNotExist()
        label(R.string.dialer_contacts_title).assertDoesNotExist()
        label(R.string.add_contact).performScrollTo().performClick()
        label(R.string.number_already_exists).assertIsDisplayed()
        compose.runOnIdle { assertNull(addedNumber) }
    }

    @Test
    @SdkSuppress(minSdkVersion = 31)
    fun expandedKeypadBlursTheLiveTabAndTurnsSolidWithoutMovingAKey() {
        var paint by mutableStateOf(Color.Red)
        var stripes by mutableStateOf(false)
        var allowed by mutableStateOf(true)
        var opacity by mutableIntStateOf(60)
        var effects by mutableStateOf(GlassEffects.ON)
        showHome(
            glass = true, allowCapture = { allowed }, opacity = { opacity }, effects = { effects },
            page = { tab ->
                Box(Modifier.fillMaxSize().appBackdropSource().drawBehind {
                    drawRect(if (tab == NavigationItem.Recents) Color.Blue else paint)
                    if (stripes) {
                        val stripe = 4.dp.toPx()
                        var y = 0f
                        while (y < size.height) {
                            drawRect(Color.Blue, Offset(0f, y), Size(size.width, stripe))
                            y += 2 * stripe
                        }
                    }
                })
            },
        )
        fun peekFill() = handle.captureToImage().toPixelMap().let { it[it.width / 12, it.height / 2] }
        val contacts = peekFill()
        label(NavigationItem.Recents.titleResId).performClick().assertIsSelected()
        val recents = peekFill()
        assertTrue(contacts.red > recents.red + 0.15f && recents.blue > contacts.blue + 0.15f)
        label(NavigationItem.Contacts.titleResId).performClick().assertIsSelected()
        handle.performClick()
        val key = compose.onNodeWithText("2").performScrollTo()
        val bounds = key.fetchSemanticsNode().boundsInRoot
        val panel = keypad.fetchSemanticsNode().boundsInRoot
        val x = (bounds.left - panel.left - with(compose.density) { 2.dp.toPx() }).toInt()
        val y = (bounds.center.y - panel.top).toInt()
        fun segment() = keypad.captureToImage().toPixelMap().let { image ->
            val radius = with(compose.density) { 8.dp.roundToPx() }
            (y - radius..y + radius).map { image[x, it] }
        }
        val red = segment().first()
        compose.runOnIdle { paint = Color.Blue }
        val blue = segment().first()
        assertTrue(red.red > blue.red + 0.15f && blue.blue > red.blue + 0.15f)
        compose.runOnIdle { opacity = 95 }
        val muted = segment().first()
        compose.runOnIdle { paint = Color.Red }
        assertTrue(segment().first().red - muted.red < red.red - blue.red - 0.1f)
        compose.runOnIdle { opacity = 60; stripes = true }
        val blurred = segment()
        assertTrue("Narrow stripes should mix rather than show through a plain alpha layer", blurred.maxOf { it.red } - blurred.minOf { it.red } < 0.10f)
        compose.runOnIdle { allowed = false }
        val solid = segment()
        compose.runOnIdle { paint = Color.Green; stripes = false; opacity = 30 }
        assertEquals(solid, segment())
        compose.runOnIdle { effects = GlassEffects.OFF; allowed = true }
        assertEquals(solid, segment())
        compose.runOnIdle { paint = Color.Red }
        assertEquals(solid, segment())
        assertEquals(bounds, key.fetchSemanticsNode().boundsInRoot)
    }

    private fun showHome(
        initialNumber: String = "",
        glass: Boolean = false,
        allowCapture: () -> Boolean = { false },
        opacity: () -> Int = { 60 },
        effects: () -> GlassEffects = { GlassEffects.AUTO },
        page: (@Composable (NavigationItem) -> Unit)? = null,
    ) {
        compose.runOnUiThread {
            ComposeTestContent.show {
                var draft by remember { mutableStateOf(initialNumber) }
                val tabs = mainNavigationTabs()
                var selectedPage by remember { mutableIntStateOf(tabs.indexOf(NavigationItem.Contacts)) }
                MaterialTheme {
                    CompositionLocalProvider(
                        LocalAppChromeStyle provides if (glass) AccentBarStyle.MODERN else AccentBarStyle.MINIMAL,
                        LocalAppBackdrop provides if (glass) remember { HazeState(initialBlurEnabled = true) } else null,
                        LocalBackdropAllowed provides allowCapture(),
                        LocalGlassAppearance provides GlassAppearance(surfacePercent = opacity()),
                        LocalGlassEffects provides effects(),
                    ) {
                        MainNavigationScaffold(
                            modifier = Modifier.testTag("window"),
                            bottomBar = {
                                Box(Modifier.testTag("bar")) {
                                    MainTabNavigationBar(tabs, selectedPage) { selectedPage = tabs.indexOf(it) }
                                }
                            },
                            dialerContent = {
                                DialerScreen(
                                    onBack = null,
                                    directory = SheetDirectory,
                                    phoneNumber = draft,
                                    onPhoneNumberChange = { draft = it },
                                    onAddContactClick = { number, _ -> addedNumber = number },
                                    phoneActions = NoOutgoingActions,
                                )
                            },
                        ) { padding -> if (page != null) page(tabs[selectedPage]) else Box(Modifier.fillMaxSize().padding(padding)) }
                    }
                }
            }
        }
    }

    private object SheetDirectory : DialerDirectory {
        override val contacts = MutableStateFlow(listOf(Contact("Test Contact", listOf(ContactPhone("42", null)))))
        override val profile = MutableStateFlow<Contact?>(null)
        override val callLogs: StateFlow<List<RecentOperation>> get() = error("Unexpected call log lookup")
        override val localOperations: StateFlow<List<RecentOperation>> get() = error("Unexpected recents lookup")
        override val topUsedContacts: Flow<List<ContactUsageStats>> get() = error("Unexpected suggestions lookup")
        override fun fetchAllRecentOperations(): Unit = error("Unexpected recents fetch")
        override suspend fun loadContactPhoto(uri: Uri): Bitmap? = error("Unexpected suggestion photo")
        override fun addRecentOperation(contact: Contact, type: RecentType, target: String) = Unit
        override fun recordCallUsage(phoneNumber: String, duration: Long) = Unit
        override suspend fun findContactByPhoneNumber(phoneNumber: String): Contact? = null
    }

    private object NoOutgoingActions : PhoneActionLauncher {
        override fun callPhoneNumber(context: Context, phoneNumber: String): Unit = error("Unexpected call")
        override fun openWhatsApp(context: Context, phoneNumber: String): Unit = error("Unexpected WhatsApp launch")
        override fun openSmsApp(context: Context, phoneNumber: String): Unit = error("Unexpected SMS")
        override fun callVoicemail(context: Context): Unit = error("Unexpected voicemail")
    }
}
