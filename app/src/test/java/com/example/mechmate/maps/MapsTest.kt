package com.example.mechmate.maps

import android.app.Activity
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ApplicationProvider
import com.example.mechmate.MainActivity
import com.example.mechmate.R
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** Tests the map part on its real screens, and saves pictures of them in app/build/screens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h820dp-xhdpi")
class MapsTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val here = Places.defaultLocation

    @Test
    fun workshopsAreNearestFirst() {
        val distances = Places.filter(WorkshopData.workshops, "", null, here).map { Places.distanceKm(here, it) }
        assertEquals(WorkshopData.workshops.size, distances.size)
        assertEquals(distances.sorted(), distances)
        // Standing in Setia Alam puts that workshop at the top.
        val first = Places.filter(WorkshopData.workshops, "", null, LatLng(3.105, 101.448)).first()
        assertEquals("ws10", first.id)
    }

    @Test
    fun searchAndServiceWorkTogether() {
        fun ids(search: String, service: String?) =
            Places.filter(WorkshopData.workshops, search, service, here).map { it.id }
        assertEquals(listOf("ws08"), ids(" kemuning ", null))
        assertEquals(setOf("ws03", "ws06", "ws10"), ids("", "Tyres").toSet())
        assertEquals(listOf("ws10"), ids("setia", "Tyres"))
        assertTrue(ids("setia", "Engine").isEmpty())
    }

    @Test
    fun homeFiltersTheListAndOpensAWorkshop() {
        val home = open<HomeActivity>()
        val list = home.findViewById<RecyclerView>(R.id.list)
        val empty = home.findViewById<View>(R.id.empty)
        assertEquals(10, list.adapter!!.itemCount)
        capture(home, "home")

        home.chip("Tyres").performClick()
        settle()
        assertEquals(3, list.adapter!!.itemCount)
        capture(home, "home_filtered")

        home.findViewById<EditText>(R.id.search).setText("nothing like this")
        settle()
        assertEquals(0, list.adapter!!.itemCount)
        assertTrue(empty.isVisible)

        home.findViewById<EditText>(R.id.search).setText("setia")
        settle()
        assertFalse(empty.isVisible)
        list.getChildAt(0).performClick()
        val opened = shadowOf(app).nextStartedActivity
        assertEquals(WorkshopDetailsActivity::class.java.name, opened.component?.className)
        assertEquals("ws10", opened.getStringExtra(WorkshopDetailsActivity.ID))
    }

    @Test
    fun theChosenServiceSurvivesRotation() {
        val controller = Robolectric.buildActivity(HomeActivity::class.java).setup()
        controller.get().chip("Tyres").performClick()
        controller.recreate()
        settle()
        val home = controller.get()
        assertTrue(home.chip("Tyres").isChecked)
        assertFalse(home.chip("All").isChecked)
        assertEquals(3, home.findViewById<RecyclerView>(R.id.list).adapter!!.itemCount)
    }

    @Test
    fun homeLeadsToMyBookings() {
        val home = open<HomeActivity>()
        home.findViewById<MaterialToolbar>(R.id.toolbar).menu.performIdentifierAction(R.id.menuMyBookings, 0)
        assertEquals(MainActivity::class.java.name, shadowOf(app).nextStartedActivity.component?.className)
        capture(open<MainActivity>(), "my_bookings")
    }

    @Test
    fun detailsStartNavigationAndCalls() {
        val details = open<WorkshopDetailsActivity>(
            Intent().putExtra(WorkshopDetailsActivity.ID, "ws03").putExtra(WorkshopDetailsActivity.DISTANCE, 1.4f),
        )
        assertEquals("Example Tyre Centre", details.findViewById<TextView>(R.id.name).text)
        assertEquals("1.4 km away", details.findViewById<TextView>(R.id.distance).text)
        capture(details, "details")

        details.findViewById<View>(R.id.call).performClick()
        assertEquals("tel:03-0000%200003", shadowOf(app).nextStartedActivity.dataString)

        // With Google Maps installed it opens there, and without it in the browser.
        shadowOf(app).checkActivities(true)
        val browser = ComponentName("test.browser", "Browser")
        shadowOf(app.packageManager).addActivityIfNotPresent(browser)
        shadowOf(app.packageManager).addIntentFilterForActivity(
            browser,
            IntentFilter(Intent.ACTION_VIEW).apply { addCategory(Intent.CATEGORY_DEFAULT); addDataScheme("https") },
        )
        details.findViewById<View>(R.id.navigate).performClick()
        assertEquals(
            "https://www.google.com/maps/dir/?api=1&destination=3.085,101.523&travelmode=driving",
            shadowOf(app).nextStartedActivity.dataString,
        )

        val maps = ComponentName("com.google.android.apps.maps", "Maps")
        shadowOf(app.packageManager).addActivityIfNotPresent(maps)
        shadowOf(app.packageManager).addIntentFilterForActivity(
            maps,
            IntentFilter(Intent.ACTION_VIEW).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataScheme("google.navigation")
            },
        )
        details.findViewById<View>(R.id.navigate).performClick()
        assertEquals("google.navigation:q=3.085,101.523", shadowOf(app).nextStartedActivity.dataString)
    }

    private inline fun <reified T : Activity> open(intent: Intent = Intent()): T {
        val activity = Robolectric.buildActivity(T::class.java, intent).setup().get()
        settle()
        while (shadowOf(app).nextStartedActivity != null) Unit // forget the permission request
        return activity
    }

    private fun Activity.chip(label: String) =
        findViewById<ChipGroup>(R.id.chips).children.first { (it as Chip).text == label } as Chip

    private fun settle() = repeat(5) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300)) }

    private fun capture(activity: Activity, name: String) {
        val root = activity.window.decorView
        val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        root.draw(Canvas(bitmap))
        val file = File("build/screens/$name.png").apply { parentFile!!.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
