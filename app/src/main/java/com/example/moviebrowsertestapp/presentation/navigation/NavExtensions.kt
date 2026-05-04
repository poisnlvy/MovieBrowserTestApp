package com.example.moviebrowsertestapp.presentation.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry

/**
 * Runs [action] only if this entry's destination is currently the top one and
 * fully resumed. Used to guard navigation callbacks against double-fire
 * (e.g. fast double-tap on a back button or a list item) which would otherwise
 * pop/push the back stack twice and land the user on an unexpected screen.
 *
 * This is the lifecycle-based pattern recommended by the AndroidX Navigation
 * team for "single-click" navigation — preferred over time-based debouncing
 * because it is deterministic regardless of animation duration or device speed.
 */
inline fun NavBackStackEntry.ifResumed(action: () -> Unit) {
    if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        action()
    }
}
