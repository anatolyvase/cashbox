package com.fichadorada.cashbox.utils

import android.app.Activity

fun hideSystemBars(activity: Activity) {
    val controller = androidx.core.view.WindowInsetsControllerCompat(
        activity.window,
        activity.window.decorView
    )
    controller.hide(
        androidx.core.view.WindowInsetsCompat.Type.systemBars()
    )
    controller.systemBarsBehavior =
        androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
}