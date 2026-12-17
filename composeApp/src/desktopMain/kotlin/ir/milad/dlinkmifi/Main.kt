package ir.milad.dlinkmifi

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ir.milad.dlinkmifi.ui.ModemAppContent
import ir.milad.dlinkmifi.viewmodel.ModemController

fun main() = application {
    val windowState = rememberWindowState(width = 1120.dp, height = 760.dp)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "مدیریت مودم جیبی D-Link"
    ) {
        val controller = remember { ModemController() }
        DisposableEffect(Unit) {
            onDispose { controller.dispose() }
        }
        ModemAppContent(controller)
    }
}
