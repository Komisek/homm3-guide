// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.view.KeyEvent
import android.view.View
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import cz.homm3guide.ui.nav.Tab
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Runs the real app on the JVM: the real activity, database and drawing code, without an emulator. Subclasses walk through the
 * screens; [picture] saves what a user would see to build/screens for a look with human eyes.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = AppTest.CZECH)
abstract class AppTest {

    /** Without animations, as when somebody switches them off in the system. The tests get twice as fast. */
    @OptIn(ExperimentalTestApi::class)
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>(object : MotionDurationScale {
        override val scaleFactor = 0f
    })

    protected val guide: Guide get() = ApplicationProvider.getApplicationContext<GuideApplication>().guide

    @Before
    fun waitForStart() {
        compose.waitUntil(20_000) { compose.onAllNodesWithTag("tab-${Tab.RULES.name}").fetchSemanticsNodes().isNotEmpty() }
    }

    @After
    fun close() {
        compose.activityRule.scenario.close()
        guide.close()
    }

    protected fun open(tab: Tab) {
        compose.onNodeWithTag("tab-${tab.name}").performClick()
        compose.waitForIdle()
    }

    /** Scrolls the list of the screen until the text is visible. */
    protected fun find(text: String): SemanticsNodeInteraction = find(hasText(text, substring = true))

    /** Like [find] for a picture, a drawing or an icon, which say in words what they show. */
    protected fun findPicture(description: String): SemanticsNodeInteraction = find(hasContentDescription(description, substring = true))

    private fun find(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        compose.onAllNodes(hasScrollToNodeAction() and hasTestTag("list")).onFirst().performScrollToNode(matcher)
        val node = compose.onAllNodes(matcher).onFirst()
        // The list has moved to the entry with the node. In an entry that is higher than the screen, the node can still be out of view.
        if (!node.isDisplayed()) node.performScrollTo()
        return node
    }

    protected fun tap(text: String) {
        find(text).performClick()
        compose.waitForIdle()
    }

    /** Taps something that is in view already, for example in a menu, sheet or dialog. The last match is the uppermost. */
    protected fun press(text: String) {
        compose.onAllNodes(hasText(text)).onLast().performClick()
        compose.waitForIdle()
    }

    /** Scrolls the list of an open picker and taps the entry. */
    protected fun pick(text: String) {
        compose.onNodeWithTag("pick-list").performScrollToNode(hasText(text, substring = true))
        compose.onNode(hasText(text, substring = true) and hasAnyAncestor(hasTestTag("pick-list"))).performClick()
        compose.waitForIdle()
    }

    /** Presses the back key in the uppermost window: a sheet or dialog closes first. */
    protected fun back() {
        compose.runOnUiThread {
            val top = windows().last()
            for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) top.dispatchKeyEvent(KeyEvent(action, KeyEvent.KEYCODE_BACK))
        }
        compose.waitForIdle()
    }

    /** Waits for something that is saved or computed in the background. */
    protected fun waitFor(condition: () -> Boolean) = compose.waitUntil(10_000) {
        compose.waitForIdle()
        condition()
    }

    /** How often a text is in view. */
    protected fun count(text: String, substring: Boolean = false): Int = compose.onAllNodes(hasText(text, substring)).fetchSemanticsNodes().size

    /** Plays the file picker that the app has just opened: the user has chosen [file]. */
    protected fun chooseFile(file: Uri) {
        val request = shadowOf(compose.activity).nextStartedActivityForResult
        assertTrue(request.intent.action in listOf(Intent.ACTION_CREATE_DOCUMENT, Intent.ACTION_OPEN_DOCUMENT))
        compose.runOnUiThread { shadowOf(compose.activity).receiveResult(request.intent, Activity.RESULT_OK, Intent().setData(file)) }
        compose.waitForIdle()
    }

    /** The address that the app has just handed over to the browser. */
    protected fun openedLink(): String {
        val intent = shadowOf(ApplicationProvider.getApplicationContext<GuideApplication>()).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, intent.action)
        return intent.dataString.orEmpty()
    }

    /** Draws all windows, the screen first and sheets or dialogs above it, into a PNG file. */
    protected fun picture(name: String) {
        compose.waitForIdle()
        val folder = File(System.getProperty("screens.dir") ?: return).apply { mkdirs() }
        compose.runOnUiThread {
            val views = windows()
            val bitmap = Bitmap.createBitmap(views.first().width, views.first().height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            for (view in views) {
                val place = IntArray(2).also(view::getLocationOnScreen)
                // The simulated window manager leaves dialogs in the corner; a real one centres them above a dimmed screen.
                if (view != views.first() && place.all { it == 0 } && view.height < bitmap.height) {
                    canvas.drawColor(Color.argb(82, 0, 0, 0))
                    place[0] = (bitmap.width - view.width) / 2
                    place[1] = (bitmap.height - view.height) / 2
                }
                canvas.save()
                canvas.translate(place[0].toFloat(), place[1].toFloat())
                view.draw(canvas)
                canvas.restore()
            }
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Suppress("PrivateApi")
    private fun windows(): List<View> {
        val type = Class.forName("android.view.WindowManagerGlobal")
        val views = type.getDeclaredField("mViews").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        return (views.get(type.getMethod("getInstance").invoke(null)) as List<View>).filter { it.width > 0 }
    }

    companion object {
        const val CZECH = "cs-rCZ-w411dp-h891dp-xhdpi"
        const val ENGLISH = "en-rUS-w411dp-h891dp-xhdpi"
    }
}

/** Lets one of the two databases grow no more, as on a device whose storage is full. */
fun Guide.fillUp(name: String) {
    val database = Guide::class.java.getDeclaredField(name).apply { isAccessible = true }.get(this) as RoomDatabase
    with(database.openHelper.writableDatabase) {
        // The limit counts for one connection. A transaction holds the one that writes.
        beginTransaction()
        query("PRAGMA max_page_count = 1").use { it.moveToFirst() }
        setTransactionSuccessful()
        endTransaction()
    }
}
