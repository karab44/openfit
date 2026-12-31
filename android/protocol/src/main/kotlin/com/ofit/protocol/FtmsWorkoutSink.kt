package com.ofit.protocol

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicLong

/**
 * A treadmill's FTMS control point (0x2AD9): send one command and get the machine's answer to it.
 * The BLE transport implements it; tests use a fake.
 */
fun interface FtmsControl {
    /** Send [payload] and return the machine's answer. Throws if the link fails or nothing answers. */
    suspend fun send(payload: ByteArray): Ftms.Response
}

/**
 * The workout engine's commands, sent to a standard FTMS treadmill (issue #1; first version by
 * cth35 in github.com/cth35/openfit, tested on a Domyos Run 500).
 *
 * Every speed and incline passes the same [SafetyLimits] as the iFit console path before anything
 * is written, and the machine's own answer decides success: a command it refuses, or that gets no
 * answer, fails the step instead of being ignored. Incline is sent so a step back to 0 % levels the
 * deck. Pausing uses FTMS "stop or pause" (pause); the next non-zero step resumes with "start or
 * resume" and then sets speed and incline.
 */
class FtmsWorkoutSink(
    private val control: FtmsControl,
    private val limits: () -> SafetyLimits,
    private val readiness: () -> MachineReadiness,
    /**
     * Take control when a workout starts on a machine that is not armed yet, as the console
     * session does on its own Start; true once the machine is armed.
     */
    private val arm: suspend () -> Boolean = { false },
    /** How this treadmill misreads speeds, if it does (issue #7). The limits above see real speeds. */
    private val correction: () -> SpeedCorrection = { SpeedCorrection.NONE },
    /** Some non-conforming machines need the incline target to settle before the speed is sent. */
    private val inclineBeforeSpeed: () -> Boolean = { false },
    /** Optional, device-specific settling hint; a missing status echo must not fail the request. */
    private val awaitInclineTarget: suspend (Double) -> Unit = {},
    /** Stage the first targets before Start and replay them after the machine's startup reset. */
    private val targetsBeforeStart: () -> Boolean = { false },
    /** Best-effort notification that the machine has completed its own startup reset. */
    private val awaitStartupReset: suspend (Double) -> Unit = {},
    /** Run the reset wait and target replay without delaying the app's start countdown. */
    private val launchStartupReapply: (suspend () -> Unit) -> Unit = {},
    /** Report a failed asynchronous target replay to the app. */
    private val onStartupReapplyFailure: (String) -> Unit = {},
) : WorkoutCommandSink {

    @Volatile
    private var paused = false
    @Volatile
    private var lastTargetInclinePercent: Double? = null
    @Volatile
    private var currentSpeedKph: Double? = null
    @Volatile
    private var currentInclinePercent: Double? = null
    private val targetsLock = Mutex()
    private val startStopLock = Mutex()
    private val runEpoch = AtomicLong()
    private val targetRevision = AtomicLong()

    /**
     * Whether a run the app started is in progress (like the console's ControlGate). Speed, incline
     * and resume are only sent while it is; Stop and Pause always are. The machine's own STOP, its
     * safety key, a reset or a lost control end it, so the app can never restart a belt someone
     * stopped at the treadmill.
     */
    @Volatile
    var ownsRun = false
        private set

    @Volatile
    override var lastRefusal: String? = null
        private set

    override suspend fun startWorkout(speedKph: Double, inclinePercent: Double): Boolean {
        val epoch = runEpoch.incrementAndGet()
        // Control is asked for at every start, armed or not: some machines (Domyos TC, seen in
        // qdomyos-zwift) drop it after each stop, and asking again when already granted is harmless.
        if (readiness() != MachineReadiness.BUSY_LOCAL) arm()
        val check = limits().check(speedKph, inclinePercent, readiness())
        if (check is LimitCheck.Refused) {
            lastRefusal = check.reason.explanation
            return false
        }
        lastRefusal = null
        lastTargetInclinePercent = null
        currentSpeedKph = speedKph
        currentInclinePercent = inclinePercent
        val stageTargets = targetsBeforeStart()
        if (stageTargets && !setTargets(speedKph, inclinePercent, epoch, beforeStart = true)) {
            return false
        }
        val started = startStopLock.withLock {
            if (runEpoch.get() != epoch) return@withLock false
            if (!accepted(Ftms.start())) return@withLock false
            if (runEpoch.get() != epoch) return@withLock false
            ownsRun = true
            true
        }
        if (!started) {
            if (runEpoch.get() != epoch) return false
            lastRefusal = lastRefusal ?: "The treadmill did not start."
            return false
        }
        paused = false
        if (stageTargets) {
            val revision = targetRevision.get()
            val startupSpeedKph = correction().toSend(speedKph)
            launchStartupReapply {
                if (!ownsRun || runEpoch.get() != epoch || targetRevision.get() != revision) return@launchStartupReapply
                awaitStartupReset(startupSpeedKph)
                if (!ownsRun || runEpoch.get() != epoch || targetRevision.get() != revision) return@launchStartupReapply
                lastTargetInclinePercent = null
                val latestSpeed = currentSpeedKph ?: speedKph
                val latestIncline = currentInclinePercent ?: inclinePercent
                if (!setTargets(latestSpeed, latestIncline, epoch)) {
                    if (ownsRun && runEpoch.get() == epoch) {
                        onStartupReapplyFailure(lastRefusal ?: "The treadmill did not take the initial targets.")
                        stopWorkout()
                    }
                }
            }
            return true
        }
        if (!setTargets(speedKph, inclinePercent, epoch)) {
            // Started but would not take the targets: do not leave it running at its own idea of speed.
            if (ownsRun && runEpoch.get() == epoch) stopWorkout()
            return false
        }
        return true
    }

    override suspend fun applyStep(speedKph: Double, inclinePercent: Double): Boolean {
        if (speedKph == 0.0) {
            targetRevision.incrementAndGet()
            paused = true
            val ok = accepted(Ftms.pause())
            if (!ok) paused = false
            return ok
        }
        if (!ownsRun) {
            lastRefusal = "The treadmill's own controls ended this run, so OpenFit sends it nothing more."
            return false
        }
        val check = limits().check(speedKph, inclinePercent, readiness())
        if (check is LimitCheck.Refused) {
            lastRefusal = check.reason.explanation
            return false
        }
        currentSpeedKph = speedKph
        currentInclinePercent = inclinePercent
        if (paused) {
            if (!accepted(Ftms.start())) return false
            paused = false
        }
        return setTargets(speedKph, inclinePercent, runEpoch.get())
    }

    override suspend fun applyIncline(inclinePercent: Double): Boolean {
        if (!ownsRun) {
            lastRefusal = "The treadmill's own controls ended this run, so OpenFit sends it nothing more."
            return false
        }
        // Speed 0 passes every speed limit: only the incline and the machine's readiness are checked.
        val check = limits().check(0.0, inclinePercent, readiness())
        if (check is LimitCheck.Refused) {
            lastRefusal = check.reason.explanation
            return false
        }
        currentInclinePercent = inclinePercent
        val accepted = accepted(Ftms.setTargetInclination(inclinePercent))
        if (accepted) lastTargetInclinePercent = Math.round(inclinePercent * 10) / 10.0
        return accepted
    }

    /** A manual control command supersedes any queued automatic startup replay. */
    fun cancelStartupReapply() {
        targetRevision.incrementAndGet()
    }

    /** Stop is the one command that must get through: up to [STOP_ATTEMPTS] tries. */
    override suspend fun stopWorkout(): Boolean {
        runEpoch.incrementAndGet()
        targetRevision.incrementAndGet()
        paused = false
        ownsRun = false
        lastTargetInclinePercent = null
        currentSpeedKph = null
        currentInclinePercent = null
        return startStopLock.withLock {
            repeat(STOP_ATTEMPTS) {
                if (accepted(Ftms.stop())) return@withLock true
            }
            false
        }
    }

    /**
     * What the machine said about itself. Returns true when it ended the app's run (its STOP, its
     * safety key, a reset, or a lost control), so the caller can end the workout and say why.
     */
    fun onMachineStatus(status: Ftms.MachineStatus): Boolean {
        if (status.event == Ftms.MachineEvent.TARGET_INCLINE_CHANGED) {
            lastTargetInclinePercent = status.targetInclinePercent
        }
        val ends = status.event in setOf(
            Ftms.MachineEvent.STOPPED_BY_USER, Ftms.MachineEvent.STOPPED_BY_SAFETY_KEY,
            Ftms.MachineEvent.RESET, Ftms.MachineEvent.CONTROL_LOST,
        )
        if (status.event == Ftms.MachineEvent.PAUSED_BY_USER) {
            targetRevision.incrementAndGet()
            paused = true
        }
        if (ends) {
            val wasOwned = ownsRun
            runEpoch.incrementAndGet()
            targetRevision.incrementAndGet()
            ownsRun = false
            paused = false
            lastTargetInclinePercent = null
            return wasOwned
        }
        return false
    }

    private suspend fun setTargets(
        speedKph: Double,
        inclinePercent: Double,
        epoch: Long,
        beforeStart: Boolean = false,
    ): Boolean = targetsLock.withLock {
        fun isCurrentRun() = runEpoch.get() == epoch && (beforeStart || ownsRun) && !paused

        if (!inclineBeforeSpeed()) {
            if (!isCurrentRun() || !accepted(Ftms.setTargetSpeed(correction().toSend(speedKph)))) {
                return@withLock false
            }
            return@withLock isCurrentRun() && accepted(Ftms.setTargetInclination(inclinePercent))
        }

        val targetIncline = Math.round(inclinePercent * 10) / 10.0
        if (lastTargetInclinePercent != targetIncline) {
            if (!isCurrentRun()) return@withLock false
            if (!accepted(Ftms.setTargetInclination(targetIncline))) return@withLock false
            lastTargetInclinePercent = targetIncline
            awaitInclineTarget(targetIncline)
            if (!isCurrentRun()) return@withLock false
        }
        if (!isCurrentRun()) return@withLock false
        accepted(Ftms.setTargetSpeed(correction().toSend(speedKph)))
    }

    /** Whether the machine accepted [payload]; a refusal or a failed link is a no, with the reason kept. */
    private suspend fun accepted(payload: ByteArray): Boolean {
        val response = runCatching { control.send(payload) }.getOrElse {
            lastRefusal = "The treadmill did not answer: ${it.message}"
            return false
        }
        if (!response.accepted) {
            lastRefusal = "The treadmill refused the command (${response.result.name.lowercase().replace('_', ' ')})."
        }
        return response.accepted
    }

    companion object {
        const val STOP_ATTEMPTS = 3
    }
}
