package com.ofit.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import android.util.Log
import com.ofit.app.settings.AppSettings

/**
 * Holds the single long-lived controller.
 *
 * The session must outlive any one screen: a workout continues while the app is in the background
 * and the screen is off. Specification requirement FR-020.
 */
class TreadmillApplication : Application() {

    /** The controller, created once for the life of the process. */
    lateinit var controller: TreadmillController
        private set

    /**
     * Applies the user's display language to the application context.
     *
     * [com.ofit.app.MainActivity] wraps its own base context the same way, but that only covers
     * the activity. Strings read off the application context — the no-treadmill message, the
     * training-plan notification — would still come out in the system language, so this wraps here
     * too and the two agree.
     *
     * Changing the language in the settings screen recreates the activity but not this object, so
     * a string resolved here keeps the previous language until the process restarts.
     */
    override fun attachBaseContext(base: Context) {
        val tag = AppSettings.storedLanguage(base)
        super.attachBaseContext(
            if (tag.isBlank()) {
                base
            } else {
                val config = Configuration(base.resources.configuration)
                config.setLocales(LocaleList.forLanguageTags(tag))
                base.createConfigurationContext(config)
            },
        )
    }

    override fun onCreate() {
        super.onCreate()
        // Installed before anything else, so that a crash during start-up is written down.
        CrashLog.install(this)
        controller = TreadmillController(this)
        createNotificationChannel()
        // Alarms do not survive a reboot or an update: re-arm the training plan reminder.
        runCatching {
            com.ofit.app.workout.PlanStore.load(this, controller.profiles.fileName("plan", "json"))
                ?.let { com.ofit.app.workout.PlanReminder.arm(this, it.reminderMinuteOfDay) }
        }
        // The foreground service is deliberately not started here. A foreground service of type
        // "connectedDevice" needs the runtime Bluetooth permission, which has not been asked for
        // yet when the application object is created, and starting one without it throws and takes
        // the whole app down. The service starts when a treadmill is actually connected, which is
        // the first moment it is needed.
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_treadmill),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.notif_channel_treadmill_desc)
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "ofit.treadmill"

        /** The tag for anything the application logs. */
        const val TAG = "ofit"
    }
}

/**
 * A failure that should be shown to the user rather than swallowed.
 *
 * Logging and carrying on is the right behaviour for a problem the app can work around, such as a
 * foreground service the system will not allow.
 */
internal fun logAndContinue(message: String, error: Throwable) {
    Log.w(TreadmillApplication.TAG, message, error)
}
