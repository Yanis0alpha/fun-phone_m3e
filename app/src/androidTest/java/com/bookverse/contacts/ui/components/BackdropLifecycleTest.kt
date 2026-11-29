package com.bookverse.contacts.ui.components

import android.app.ActivityManager
import android.os.PowerManager
import android.view.WindowManager
import androidx.test.filters.SdkSuppress
import com.bookverse.contacts.settings.GlassEffects
import org.junit.Assume.assumeFalse
import org.junit.Before
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import com.bookverse.contacts.ui.auth.ProtectedScreenHost
import com.bookverse.contacts.ui.auth.rememberPasswordAuthState
import com.bookverse.contacts.ui.navigation.allowsBackdrop
import com.bookverse.contacts.ui.theme.ContactsAppTheme
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.viewmodel.AppSettingsViewModel
import com.bookverse.contacts.ui.theme.ThemeMode
import com.bookverse.contacts.utils.SecondaryScreen
import dev.chrisbanes.haze.HazeState
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@SdkSuppress(minSdkVersion = 31)
class BackdropLifecycleTest {
    @get:Rule val compose = createAndroidComposeRule<ComposeTestHostActivity>()
    private val models = ViewModelStore()
    @Before fun requireLiveRendering() {
        assumeFalse(compose.activity.getSystemService(ActivityManager::class.java).isLowRamDevice)
        assumeFalse(compose.activity.getSystemService(PowerManager::class.java).isPowerSaveMode)
    }
    @After fun clearModels() { compose.runOnIdle { models.clear() } }

    @Test
    fun backgroundingDropsTheBackdropAndReturningCreatesANewOne() {
        lateinit var owner: TestOwner
        var backdrop: HazeState? = null
        compose.runOnUiThread {
            owner = TestOwner()
            ComposeTestContent.show {
                ContactsAppTheme(themeMode = ThemeMode.SYSTEM, accentBarStyle = AccentBarStyle.MODERN, glassEffects = GlassEffects.ON) {
                    CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                        SharedScreenPaper {
                            val current = LocalAppBackdrop.current
                            SideEffect { backdrop = current }
                            AppScreenScaffold { Box(Modifier.fillMaxSize()) }
                        }
                    }
                }
            }
        }
        val first = compose.runOnIdle { assertNotNull(backdrop); backdrop }
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
        compose.runOnIdle { assertNull(backdrop) }
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
        compose.runOnIdle { assertNotNull(backdrop); assertNotSame(first, backdrop) }
    }

    @Test
    fun authenticatedGlassIsRemovedOnLockAndSecureWindowsRemainProtected() {
        val settings = AppSettingsViewModel(GlassSettingsStore())
        lateinit var owner: TestOwner
        var route by mutableStateOf(SecondaryScreen.PASSWORD_LIST)
        var backdrop: HazeState? = null
        var windowBackdrop: HazeState? = null
        var lockEvents = 0
        compose.runOnUiThread {
            models.put("settings", settings)
            settings.setPasswordManagerEnabled(compose.activity, true)
            settings.setSensitiveSectionsLock(compose.activity, true)
            owner = TestOwner()
            ComposeTestContent.show {
                ContactsAppTheme(themeMode = ThemeMode.SYSTEM, accentBarStyle = AccentBarStyle.MODERN, glassEffects = GlassEffects.ON) {
                    CompositionLocalProvider(LocalLifecycleOwner provides owner, LocalBackdropAllowed provides route.allowsBackdrop()) {
                        SharedScreenPaper {
                            val windowState = LocalAppBackdrop.current
                            SideEffect { windowBackdrop = windowState }
                            ProtectedScreenHost(route, false, settings, rememberPasswordAuthState(settings), {}, { lockEvents++ }) {
                                AppScreenScaffold {
                                    val current = LocalAppBackdrop.current
                                    SideEffect { backdrop = current }
                                    DisposableEffect(Unit) { onDispose { backdrop = null } }
                                    Text("Synthetic protected content")
                                }
                            }
                        }
                    }
                }
            }
        }
        for (screen in listOf(SecondaryScreen.PASSWORD_LIST, SecondaryScreen.EXPENSES)) {
            compose.runOnIdle { route = screen }
            compose.onNodeWithText("Synthetic protected content").assertDoesNotExist()
            compose.runOnIdle {
                assertNull(backdrop)
                assertTrue(windowBackdrop?.areas?.size == 1)
                assertTrue(isSecure())
            }
            compose.runOnIdle { settings.unlockProtectedSession() }
            compose.onNodeWithText("Synthetic protected content").assertIsDisplayed()
            compose.runOnIdle {
                assertTrue(backdrop === windowBackdrop && windowBackdrop?.areas?.size == 2)
                assertTrue(isSecure())
            }
            val unlockedBackdrop = backdrop
            compose.runOnIdle { settings.lockProtectedSession() }
            compose.onNodeWithText("Synthetic protected content").assertDoesNotExist()
            compose.runOnIdle {
                assertTrue(windowBackdrop === unlockedBackdrop && windowBackdrop?.areas?.size == 1)
                assertNull(backdrop)
                assertTrue(isSecure())
                settings.unlockProtectedSession()
            }
            compose.onNodeWithText("Synthetic protected content").assertIsDisplayed()
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
            compose.runOnIdle {
                assertFalse(settings.protectedSessionUnlocked.value)
                assertNull(windowBackdrop)
                assertNull(backdrop)
                assertTrue(unlockedBackdrop?.areas?.isEmpty() == true)
                assertTrue(isSecure())
            }
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
            compose.onNodeWithText(compose.activity.getString(R.string.auth_required)).assertIsDisplayed()
        }
        compose.runOnIdle { assertTrue(lockEvents >= 2); route = SecondaryScreen.PASSWORDS_NEW }
        compose.runOnIdle { assertNull(windowBackdrop); assertNull(backdrop); assertTrue(isSecure()); route = SecondaryScreen.DETAIL }
        compose.runOnIdle { assertFalse(isSecure()) }
    }

    private fun isSecure() = compose.activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
    private class TestOwner : LifecycleOwner {
        val registry = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val lifecycle: Lifecycle get() = registry
    }
}
