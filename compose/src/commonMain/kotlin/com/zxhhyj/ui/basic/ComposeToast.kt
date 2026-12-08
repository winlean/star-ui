// Modified from Star Music for Star UI: platform-independent, token-driven toast queue.
package com.zxhhyj.ui.basic

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.zxhhyj.ui.theme.StarTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/** A queued message overlay; mount a single host per application. Original author: markrenChina. */
object ComposeToast {
    private val messages = MutableStateFlow<List<String>>(emptyList())

    fun postToast(message: String) {
        messages.update { it + message }
    }

    @Composable
    fun ComposeToast(modifier: Modifier = Modifier.fillMaxSize()) {
        val queue by messages.collectAsState()
        LaunchedEffect(Unit) {
            while (true) {
                messages.first { it.isNotEmpty() }
                delay(1500)
                messages.update { it.drop(1) }
            }
        }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = queue.firstOrNull(),
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "toast",
            ) { message ->
                if (message != null) {
                    Text(
                        text = message,
                        color = StarTheme.colors.onToast,
                        style = StarTheme.typography.body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .background(StarTheme.colors.toastContainer, StarTheme.shapes.card)
                            .padding(horizontal = StarTheme.spacing.lg, vertical = StarTheme.sizes.itemVerticalPadding),
                    )
                }
            }
        }
    }
}
