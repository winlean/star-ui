package com.zxhhyj.ui.examples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.window
import org.w3c.dom.events.Event

private fun currentPage(): GalleryPage = GalleryPage.entries.firstOrNull {
    it.path == window.location.hash.removePrefix("#")
} ?: GalleryPage.Overview

private fun pageUrl(page: GalleryPage) = window.location.pathname + window.location.search +
    if (page.path.isEmpty()) "" else "#${page.path}"

/** A deep link opens without a previous gallery entry, so its back button must stay inside the demo. */
@Composable
fun BrowserGallery() {
    var current by remember { mutableStateOf(currentPage()) }
    DisposableEffect(Unit) {
        val sync: (Event) -> Unit = { current = currentPage() }
        window.addEventListener("popstate", sync)
        window.addEventListener("hashchange", sync)
        onDispose {
            window.removeEventListener("popstate", sync)
            window.removeEventListener("hashchange", sync)
        }
    }
    ComponentGallery(current, navigate = { next ->
        if (next != current) {
            window.history.pushState("star-gallery".toJsString(), "", pageUrl(next))
            current = next
        }
    }, goBack = {
        if (window.history.state?.toString() == "star-gallery") {
            window.history.back()
        } else {
            current = current.parent ?: GalleryPage.Overview
            window.history.replaceState(null, "", pageUrl(current))
        }
    })
}
