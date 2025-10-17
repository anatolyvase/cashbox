package com.fichadorada.cashbox.utils

import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.ViewTreeObserver
import android.view.Window
import androidx.core.view.*

object ImmersiveManager {

    fun applyAndGuard(window: Window, root: View) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val controller = WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars())
        }

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )

        val preDrawListener = object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                val visible = ViewCompat.getRootWindowInsets(root)?.isVisible(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                ) == true
                if (visible) {
                    controller.hide(
                        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                    )
                    return false
                }
                root.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        }
        root.viewTreeObserver.addOnPreDrawListener(preDrawListener)

        ViewCompat.setWindowInsetsAnimationCallback(
            root,
            object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_STOP) {
                override fun onStart(
                    animation: WindowInsetsAnimationCompat,
                    bounds: WindowInsetsAnimationCompat.BoundsCompat
                ): WindowInsetsAnimationCompat.BoundsCompat {
                    if (animation.typeMask and
                        (WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()) != 0
                    ) {
                        controller.hide(
                            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                        )
                    }
                    return bounds
                }

                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: MutableList<WindowInsetsAnimationCompat>
                ): WindowInsetsCompat {
                    return insets
                }
            }
        )

        val focusListener = ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (hasFocus) {
                controller.hide(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                )
            }
        }
        root.viewTreeObserver.addOnWindowFocusChangeListener(focusListener)

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            if (insets.isVisible(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                )
            ) {
                controller.hide(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.navigationBars()
                )
            }
            insets
        }

        root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) {
                ViewCompat.setWindowInsetsAnimationCallback(v, null)
                ViewCompat.setOnApplyWindowInsetsListener(v, null)
                runCatching { v.viewTreeObserver.removeOnPreDrawListener(preDrawListener) }
            }
        })
    }
}