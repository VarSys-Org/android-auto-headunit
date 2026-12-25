package com.andrerinas.openheadunit.main

import android.app.Application
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.fragment.app.FragmentContainerView
import com.andrerinas.openheadunit.R
import com.andrerinas.openheadunit.utils.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The connection screen on the Ola S1 dash: 1024x600, Android 10, landscape. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [29], qualifiers = "w1024dp-h600dp-land-mdpi")
class OlaS1MainScreenTest {
    private val context = ContextThemeWrapper(RuntimeEnvironment.getApplication(), R.style.AppTheme)

    /** The whole of activity_main, with a plain frame where the NavHostFragment needs an activity. */
    private fun mainScreen(vararg shown: Int): View {
        val inflater = LayoutInflater.from(context).cloneInContext(context)
        inflater.factory = LayoutInflater.Factory { name, ctx, attrs ->
            if (name == FragmentContainerView::class.java.name) FrameLayout(ctx, attrs) else null
        }
        val root = inflater.inflate(R.layout.activity_main, null)
        for (id in shown) root.findViewById<View>(id).visibility = View.VISIBLE
        root.measure(View.MeasureSpec.makeMeasureSpec(1024, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(600, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, 1024, 600)
        return root
    }

    private fun assertTouchable(view: View) {
        val name = context.resources.getResourceEntryName(view.id)
        assertTrue("$name is ${view.width}x${view.height}dp", view.width >= 48 && view.height >= 48)
    }

    @Test
    fun `every button over the connection screen is at least 48dp`() {
        val root = mainScreen(R.id.auto_connect_pill, R.id.connection_issue_banner,
            R.id.projection_health_card, R.id.auto_connect_loading_overlay)
        for (id in listOf(R.id.auto_connect_pill_cancel, R.id.connection_issue_dismiss,
            R.id.projection_health_later, R.id.projection_health_apply, R.id.auto_connect_loading_cancel)) {
            assertTouchable(root.findViewById(id))
        }
    }

    @Test
    fun `the home's own touch sizes are at least 48dp`() {
        for (id in listOf(R.dimen.home_tile_size, R.dimen.home_cta_height, R.dimen.home_secondary_cta_height,
            R.dimen.home_favorites_height, R.dimen.home_dots_height, R.dimen.home_dot_touch_width,
            R.dimen.home_action_row_height)) {
            val size = context.resources.getDimension(id)
            assertTrue("${context.resources.getResourceEntryName(id)} is $size", size >= 48f)
        }
    }

    @Test
    fun `the splash and the default vehicle carry the VarSys name`() {
        val splash = mainScreen().findViewById<View>(R.id.splash_overlay)
        val texts = ArrayList<View>()
        splash.findViewsWithText(texts, "Android Auto (VarSys)", View.FIND_VIEWS_WITH_TEXT)
        assertEquals(1, texts.size)
        assertEquals("the name fits on one line", 1, (texts.single() as TextView).lineCount)
        assertEquals("Android Auto (VarSys)", Settings(context).vehicleDisplayName)
    }

    @Test
    fun `the launcher shows the VarSys name`() = assertLauncherName()

    @Test
    @Config(qualifiers = "hi-w1024dp-h600dp-land-mdpi")
    fun `the launcher shows the VarSys name in a translated language`() = assertLauncherName()

    private fun assertLauncherName() =
        assertEquals("Android Auto (VarSys)", context.getString(context.applicationInfo.labelRes))
}
