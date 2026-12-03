package info.cemu.cemu.tv

import android.app.Activity
import android.app.ActivityManager
import android.app.ActivityOptions
import android.app.Presentation
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Display
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import info.cemu.cemu.MainActivity
import info.cemu.cemu.common.android.display.DisplayUtils
import info.cemu.cemu.common.ui.components.ActivityContent
import info.cemu.cemu.common.ui.components.TvScreen
import info.cemu.cemu.common.ui.localization.TranslatableContent
import java.lang.ref.WeakReference

class TvActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        current = WeakReference(this)
        setContent {
            TranslatableContent {
                ActivityContent(rindStripe = false) {
                    TvScreen()
                }
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val menus = DualScreen.menusActivity()
        if (menus != null) return menus.dispatchKeyEvent(event)
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val menus = DualScreen.menusActivity()
        if (menus != null) return menus.dispatchGenericMotionEvent(event)
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onResume() {
        super.onResume()
        window.decorView.postDelayed({ DualScreen.focusMenus(this) }, 300)
    }

    override fun onDestroy() {
        if (current?.get() === this) current = null
        super.onDestroy()
    }

    companion object {
        private var current: WeakReference<TvActivity>? = null

        fun finishCurrent() {
            current?.get()?.finish()
            current = null
        }

        fun isShownOn(displayId: Int): Boolean {
            val activity = current?.get() ?: return false
            return !activity.isFinishing && activity.display?.displayId == displayId
        }
    }
}

object DualScreen {
    private var menus: WeakReference<Activity>? = null

    fun attachMenus(activity: Activity) {
        menus = WeakReference(activity)
    }

    fun isMenus(activity: Activity) = menus?.get() === activity

    fun menusActivity(): Activity? = menus?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    fun tvDisplayId(activity: Activity): Int? {
        val external = DisplayUtils.getExternalDisplay(activity) ?: return null
        val current = activity.display?.displayId ?: Display.DEFAULT_DISPLAY
        return if (current == external.displayId) Display.DEFAULT_DISPLAY else external.displayId
    }

    private var presentation: TvPresentation? = null

    fun showTv(activity: ComponentActivity) {
        val target = tvDisplayId(activity) ?: return
        val external = DisplayUtils.getExternalDisplay(activity)
        if (external != null && external.displayId == target) {
            TvActivity.finishCurrent()
            if (presentation?.display?.displayId != target || presentation?.isShowing != true) {
                presentation?.dismiss()
                presentation = TvPresentation(activity, external).also { runCatching { it.show() } }
            }
            return
        }
        hideTv()
        if (!TvActivity.isShownOn(target)) {
            TvActivity.finishCurrent()
            val intent = Intent(activity, TvActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            runCatching {
                activity.startActivity(intent, ActivityOptions.makeBasic().setLaunchDisplayId(target).toBundle())
            }
        }
        activity.window.decorView.postDelayed({ focusMenus(activity) }, 400)
    }

    fun focusMenus(context: Context) {
        val activityManager = context.getSystemService(ActivityManager::class.java) ?: return
        runCatching {
            activityManager.appTasks
                .firstOrNull { it.taskInfo.baseActivity?.className == MainActivity::class.java.name }
                ?.moveToFront()
        }
    }

    fun hideTv() {
        runCatching { presentation?.dismiss() }
        presentation = null
    }
}

class TvPresentation(
    private val activity: ComponentActivity,
    display: Display,
) : Presentation(activity, display) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        )
        setContentView(
            ComposeView(context).apply {
                setViewTreeLifecycleOwner(activity)
                setViewTreeViewModelStoreOwner(activity)
                setViewTreeSavedStateRegistryOwner(activity)
                setContent {
                    TranslatableContent {
                        ActivityContent(rindStripe = false) {
                            TvScreen()
                        }
                    }
                }
            }
        )
    }
}
