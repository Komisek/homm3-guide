// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowLooper
import org.robolectric.shadows.ShadowNetworkCapabilities

/** The parts of the download that talk to Android. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [26, 35], application = PictureApp::class)
class PictureSystemTest {
    private val app: PictureApp = ApplicationProvider.getApplicationContext()
    private val scheduler: JobScheduler = app.getSystemService(JobScheduler::class.java)

    @After
    fun close() = app.guide.close()

    private fun waitFor(condition: () -> Boolean) {
        val end = System.nanoTime() + 20_000_000_000
        while (!condition()) {
            assertTrue("this takes too long", System.nanoTime() < end)
            ShadowLooper.idleMainLooper()
            Thread.sleep(10)
        }
    }

    // ------------------------------------------------------------------------------------------ networks

    private fun abilities(transport: Int, vararg can: Int): NetworkCapabilities = ShadowNetworkCapabilities.newInstance().also { abilities ->
        shadowOf(abilities).addTransportType(transport)
        for (ability in ALL_ABILITIES) if (ability in can) shadowOf(abilities).addCapability(ability) else shadowOf(abilities).removeCapability(ability)
    }

    @Test
    fun `only wifi and cable without a data limit are free`() {
        val internet = NetworkCapabilities.NET_CAPABILITY_INTERNET
        val unlimited = NetworkCapabilities.NET_CAPABILITY_NOT_METERED
        assertTrue(AndroidNetworks.isFree(abilities(NetworkCapabilities.TRANSPORT_WIFI, internet, unlimited)))
        assertTrue(AndroidNetworks.isFree(abilities(NetworkCapabilities.TRANSPORT_ETHERNET, internet, unlimited)))
        assertFalse("a phone that shares its data", AndroidNetworks.isFree(abilities(NetworkCapabilities.TRANSPORT_WIFI, internet)))
        assertFalse("mobile data", AndroidNetworks.isFree(abilities(NetworkCapabilities.TRANSPORT_CELLULAR, internet)))
        assertFalse("mobile data without a limit", AndroidNetworks.isFree(abilities(NetworkCapabilities.TRANSPORT_CELLULAR, internet, unlimited)))
    }

    @Test
    fun `the network of the device is watched`() {
        val manager = app.getSystemService(ConnectivityManager::class.java)
        val networks = AndroidNetworks(manager)
        val network: Network = manager.activeNetwork!!
        shadowOf(manager).setNetworkCapabilities(network, abilities(NetworkCapabilities.TRANSPORT_WIFI, NetworkCapabilities.NET_CAPABILITY_INTERNET, NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
        fun now() = runBlocking { withTimeout(5_000) { networks.way.first() } }
        assertEquals(true, now()?.isFree)
        shadowOf(manager).setNetworkCapabilities(network, abilities(NetworkCapabilities.TRANSPORT_CELLULAR, NetworkCapabilities.NET_CAPABILITY_INTERNET))
        assertEquals(false, now()?.isFree)
        // A network that leads nowhere, for example to a printer.
        shadowOf(manager).setNetworkCapabilities(network, abilities(NetworkCapabilities.TRANSPORT_WIFI, NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
        assertNull(now())
        shadowOf(manager).setDefaultNetworkActive(false)
        shadowOf(manager).setActiveNetworkInfo(null)
        assertNull(now())
        assertTrue("nobody listens any more", shadowOf(manager).networkCallbacks.isEmpty())
    }

    // ------------------------------------------------------------------------------------------ the job

    @Suppress("DEPRECATION")
    private fun wantedNetwork(): Int? = scheduler.allPendingJobs.singleOrNull()?.networkType

    @Test
    fun `the job waits for the network that the settings ask for`() {
        val keeper = JobKeeper(app)
        assertNull(wantedNetwork())
        keeper.keep(onlyFree = true)
        assertEquals(JobInfo.NETWORK_TYPE_UNMETERED, wantedNetwork())
        assertEquals(PictureJob::class.java.name, scheduler.allPendingJobs.single().service.className)
        keeper.keep(onlyFree = false)
        assertEquals(JobInfo.NETWORK_TYPE_ANY, wantedNetwork())
        keeper.release()
        assertNull(wantedNetwork())
    }

    @Test
    fun `a job runs as long as the download, also when it has started the app`() {
        app.networks.none()
        val pictures = app.guide.pictures
        pictures.download(setOf("trays"), withWeb = false)
        waitFor { pictures.status.value.order.isActive && wantedNetwork() != null }
        val job = Robolectric.buildService(PictureJob::class.java).create().get()
        assertTrue("the job goes on in the background", job.onStartJob(Shadow.newInstanceOf(JobParameters::class.java)))
        ShadowLooper.idleMainLooper()
        assertFalse(shadowOf(job).isJobFinished)
        assertTrue("the system may stop it, but it has to come back", job.onStopJob(Shadow.newInstanceOf(JobParameters::class.java)))
        assertTrue(job.onStartJob(Shadow.newInstanceOf(JobParameters::class.java)))
        app.networks.wifi()
        waitFor { shadowOf(job).isJobFinished }
        assertFalse(shadowOf(job).isRescheduleNeeded)
        assertFalse("nothing is left to do", job.onStopJob(Shadow.newInstanceOf(JobParameters::class.java)))
        waitFor { wantedNetwork() == null }
        assertTrue(pictures.available.value.isNotEmpty())
        assertNotNull(app.publisher.requests.firstOrNull())
    }

    private companion object {
        val ALL_ABILITIES = listOf(NetworkCapabilities.NET_CAPABILITY_INTERNET, NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
