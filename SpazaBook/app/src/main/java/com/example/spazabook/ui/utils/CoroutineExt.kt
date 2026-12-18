package com.example.spazabook.ui.utils

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Crash-proof launch. Same shape as viewModelScope.launchSafe { }, but any uncaught
// error (e.g. UnknownHostException when offline) is logged and handled instead of
// crashing the app. CancellationException is rethrown so coroutine cancellation
// still works normally. Pass onError to surface a message (e.g. a Toast); the
// default just swallows after logging, which is enough to prevent the crash.
fun CoroutineScope.launchSafe(
    tag: String = "SpazaBook",
    onError: (Throwable) -> Unit = {},
    block: suspend CoroutineScope.() -> Unit
): Job = launch {
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Log.e(tag, "Coroutine failed (offline or server error): ${e.message}", e)
        onError(e)
    }
}