package com.bookverse.contacts.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.staticCompositionLocalOf

/** Saves only scroll offsets, never the destination's content or form fields. */
class AppBarStateRegistry {
    private val lists = mutableMapOf<String, LazyListState>()

    fun listFor(route: String) = lists.getOrPut(route) { LazyListState() }

    companion object {
        val Saver = listSaver<AppBarStateRegistry, Any>(
            save = { registry ->
                registry.lists.flatMap { (route, state) ->
                    listOf("list/$route", 0f, state.firstVisibleItemIndex.toFloat(), state.firstVisibleItemScrollOffset.toFloat())
                }
            },
            restore = { values ->
                AppBarStateRegistry().apply {
                    values.chunked(4).forEach { (route, _, index, offset) ->
                        if ((route as String).startsWith("list/")) {
                            lists[route.removePrefix("list/")] = LazyListState((index as Float).toInt(), (offset as Float).toInt())
                        }
                    }
                }
            },
        )
    }
}

val LocalAppBarStateRegistry = staticCompositionLocalOf<AppBarStateRegistry?> { null }
val LocalAppBarRoute = staticCompositionLocalOf { "" }

@Composable
fun rememberAppBarStateRegistry() = rememberSaveable(saver = AppBarStateRegistry.Saver) {
    AppBarStateRegistry()
}

@Composable
fun rememberDestinationListState(key: String = "content"): LazyListState =
    LocalAppBarStateRegistry.current?.listFor("${LocalAppBarRoute.current}/$key") ?: rememberLazyListState()
