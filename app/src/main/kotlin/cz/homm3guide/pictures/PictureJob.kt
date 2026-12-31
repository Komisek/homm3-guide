// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import cz.homm3guide.GuideApplication
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Tells Android that a download is running. The work itself is done by [Pictures], also while no screen is open. As long as this job
 * runs, the system keeps the process; when it has ended the process, it starts the job again as soon as there is a suitable network, and
 * the download goes on where it was.
 */
class PictureJob : JobService() {
    private var watch: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val guide = (application as GuideApplication).guide
        watch = guide.scope.launch {
            guide.pictures.prepare()
            guide.pictures.status.first { !it.order.isActive }
            jobFinished(params, false)
        }
        return true
    }

    /** The system wants the job to end, for example because the Wi-Fi is gone. It may come back while there is something to do. */
    override fun onStopJob(params: JobParameters): Boolean {
        watch?.cancel()
        return (application as GuideApplication).guide.pictures.status.value.order.isActive
    }
}

/** The [Keeper] of the app. It needs no permission and shows no notification. */
class JobKeeper(private val context: Context) : Keeper {
    private val scheduler = context.getSystemService(JobScheduler::class.java)

    override fun keep(onlyFree: Boolean) {
        val network = if (onlyFree) JobInfo.NETWORK_TYPE_UNMETERED else JobInfo.NETWORK_TYPE_ANY
        // The job that has just started this process must not be replaced by itself.
        @Suppress("DEPRECATION")
        if (scheduler.getPendingJob(ID)?.networkType == network) return
        scheduler.schedule(JobInfo.Builder(ID, ComponentName(context, PictureJob::class.java)).setRequiredNetworkType(network).build())
    }

    override fun release() = scheduler.cancel(ID)

    private companion object {
        const val ID = 1
    }
}
