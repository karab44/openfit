package com.ofit.app.workout
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.app.browse.ProfileArt
import com.ofit.protocol.HistoryEntry
import com.ofit.protocol.TrainingPlans
import com.ofit.protocol.WorkoutProgram
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/** Training plans (P11/P12): pick one, choose days and a reminder, then follow it session by session. */
@Composable
fun PlansScreen(
    profileKey: String,
    history: List<HistoryEntry>,
    onStart: (WorkoutProgram) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var enrollment by remember(profileKey) { mutableStateOf(PlanStore.load(context, profileKey)) }
    var choosing by remember { mutableStateOf<TrainingPlans.Plan?>(null) }
    val status = enrollment?.let { TrainingPlans.status(it, history) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        com.ofit.app.ui.ScreenHeader(stringResource(R.string.screen_training_plans), stringResource(R.string.screen_training_plans_sub), onBack = onBack)
        val picked = choosing
        when {
            picked != null -> PlanSetup(picked, onCancel = { choosing = null }) { days, reminder ->
                val e = TrainingPlans.Enrollment(picked.id, System.currentTimeMillis(), days, reminder)
                PlanStore.save(context, profileKey, e)
                enrollment = e
                choosing = null
            }
            status != null -> FollowedPlan(
                status,
                enrollment!!,
                onStart = onStart,
                onChange = { e -> PlanStore.save(context, profileKey, e); enrollment = e },
                onLeave = { PlanStore.clear(context, profileKey); enrollment = null },
            )
            else -> {
                Text(stringResource(R.string.plans_pick_plan), color = Color(0xCCFFFFFF))
                TrainingPlans.ALL.forEach { plan -> PlanCard(plan) { choosing = plan } }
            }
        }
    }
}

@Composable
private fun PlanCard(plan: TrainingPlans.Plan, onPick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    // The plan in focus: while its Choose button holds D-pad focus, the whole card takes the
    // 3dp white frame other selected elements use (QuickStart, Trails); at rest it keeps the
    // 1dp faint frame, so the focused one stands out.
    var focused by remember(plan.id) { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0x33FFFFFF), RoundedCornerShape(24.dp))
            .focusProperties { canFocus = false } // TV remote: the Choose button does the same (issue #2)
            .clickable(onClick = onPick)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // The busiest session draws the plan best (intervals rather than a flat block).
        val sessions = remember(plan) { List(plan.totalSessions) { plan.session(it) } }
        // On a narrow screen the picture gives way: it left the plan's name two letters a line.
        val roomy = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 700
        if (roomy) ProfileArt(sessions.maxBy { it.steps.size }.steps, accent, Modifier.width(220.dp).height(110.dp).clip(RoundedCornerShape(16.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(planNameRes(plan.id)), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(planDetailRes(plan.id)), color = Color(0xCCFFFFFF))
            val shortest = sessions.minOf { it.totalDurationSeconds }
            val longest = sessions.maxOf { it.totalDurationSeconds }
            fun mins(s: Int) = (s + 30) / 60
            fun span(s: Int) = if (mins(s) < 90) "${mins(s)} min" else "%d h %02d".format(mins(s) / 60, mins(s) % 60)
            // Built from resources: the old inline "about X each" / "X to Y" leaked English into
            // every locale, since it was spliced into an otherwise translated format string.
            val length = if (mins(longest) - mins(shortest) <= 10) {
                stringResource(R.string.plans_length_about_format, span(longest))
            } else {
                stringResource(R.string.plans_length_range_format, span(shortest), span(longest))
            }
            Text(stringResource(R.string.weeks_sessions_format, plan.weeks, plan.sessionsPerWeek, length), color = Color(0x99FFFFFF))
        }
        Button(onClick = onPick, modifier = Modifier.onFocusChanged { focused = it.isFocused }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) { Text(stringResource(R.string.action_choose)) }
    }
}

private val WEEK = listOf(
    DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY,
)

private fun clockText(minute: Int): String {
    val h = minute / 60
    val m = minute % 60
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, if (h < 12) "AM" else "PM")
}

@Composable
private fun DayChips(days: Set<DayOfWeek>, onToggle: (DayOfWeek) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        WEEK.forEach { d ->
            val on = d in days
            Box(
                Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (on) accent else Color(0x14FFFFFF))
                    .clickable { onToggle(d) },
                contentAlignment = Alignment.Center,
            ) {
                Text(d.getDisplayName(TextStyle.SHORT, Locale.getDefault()), fontWeight = FontWeight.Bold, color = if (on) Color.Black else Color.White)
            }
        }
    }
}

@Composable
private fun ReminderRow(minute: Int?, onChange: (Int?) -> Unit) {
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.history_remind_training), style = MaterialTheme.typography.titleMedium)
            Text(
                if (minute == null) stringResource(R.string.plans_no_reminder) else stringResource(R.string.plans_reminder_at, clockText(minute)),
                color = Color(0x99FFFFFF),
            )
        }
        if (minute != null) {
            OutlinedButton(onClick = { onChange((minute - 30).mod(24 * 60)) }, modifier = Modifier.size(72.dp), shape = RoundedCornerShape(18.dp)) { Text("−", fontSize = 28.sp) }
            OutlinedButton(onClick = { onChange((minute + 30).mod(24 * 60)) }, modifier = Modifier.size(72.dp), shape = RoundedCornerShape(18.dp)) { Text("+", fontSize = 28.sp) }
        }
        Switch(checked = minute != null, onCheckedChange = { on ->
            if (on && Build.VERSION.SDK_INT >= 33) askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
            onChange(if (on) 18 * 60 else null)
        })
    }
}

@Composable
private fun PlanSetup(plan: TrainingPlans.Plan, onCancel: () -> Unit, onConfirm: (Set<DayOfWeek>, Int?) -> Unit) {
    var days by remember(plan) { mutableStateOf(plan.suggestedDays) }
    var reminder by remember(plan) { mutableStateOf<Int?>(18 * 60) }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            // The plan in focus: same 3dp white frame as other selected elements (QuickStart, Trails).
            .border(3.dp, Color.White, RoundedCornerShape(24.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(stringResource(planNameRes(plan.id)), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(planDetailRes(plan.id)), color = Color(0xCCFFFFFF))
        Text(stringResource(R.string.which_days_format, plan.sessionsPerWeek), style = MaterialTheme.typography.titleMedium)
        DayChips(days) { d -> days = if (d in days) days - d else days + d }
        ReminderRow(reminder) { reminder = it }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                // The reminder is on by default, so ask for notifications here (Android 13+).
                if (reminder != null && Build.VERSION.SDK_INT >= 33) askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
                onConfirm(days, reminder)
            }, enabled = days.isNotEmpty()) { Text(stringResource(R.string.series_start_plan)) }
            TextButton(onClick = onCancel) { Text(stringResource(R.string.action_back)) }
        }
    }
}

@Composable
private fun FollowedPlan(
    status: TrainingPlans.Status,
    enrollment: TrainingPlans.Enrollment,
    onStart: (WorkoutProgram) -> Unit,
    onChange: (TrainingPlans.Enrollment) -> Unit,
    onLeave: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val plan = status.plan
    var confirmLeave by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(accent.copy(alpha = 0.35f), Color(0xFF1A1A1A))))
            // The plan in focus: same 3dp white frame as other selected elements (QuickStart, Trails).
            .border(3.dp, Color.White, RoundedCornerShape(24.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(R.string.label_your_plan), style = MaterialTheme.typography.labelMedium, color = Color(0xCCFFFFFF))
        Text(stringResource(planNameRes(plan.id)), fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text(
            if (status.finished) stringResource(R.string.plan_all_done, plan.totalSessions)
            else stringResource(R.string.plan_week_progress, status.week, plan.weeks, status.done, plan.totalSessions),
            color = Color(0xCCFFFFFF),
        )
        LinearProgressIndicator(
            progress = { status.progress },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = if (status.finished) Color(0xFF34D399) else accent,
            trackColor = Color(0x22FFFFFF),
        )
        // One row of dots per week: filled when done, ringed for the next session.
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(plan.weeks) { w ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.week_format, w + 1), Modifier.width(72.dp), color = Color(0x99FFFFFF), fontSize = 13.sp)
                    repeat(plan.sessionsPerWeek) { s ->
                        val i = w * plan.sessionsPerWeek + s
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (i < status.done) accent else Color(0x18FFFFFF))
                                .then(if (i == status.done) Modifier.border(2.dp, Color.White, CircleShape) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (i < status.done) Icon(Icons.Filled.Check, null, Modifier.size(14.dp), tint = Color.Black)
                        }
                    }
                }
            }
        }
        status.next?.let { next ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileArt(next.steps, accent, Modifier.width(240.dp).height(96.dp).clip(RoundedCornerShape(16.dp)))
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            status.dueToday -> stringResource(R.string.plans_today)
                            status.doneToday -> stringResource(R.string.plans_done_today_next_up)
                            else -> stringResource(R.string.plans_next_up)
                        },
                        style = MaterialTheme.typography.labelMedium, color = Color(0xCCFFFFFF),
                    )
                    Text(planSessionText(next.name), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.minutes_format, next.totalDurationSeconds / 60), color = Color(0xCCFFFFFF))
                }
                Button(
                    onClick = { onStart(next) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                ) {
                    Icon(Icons.Filled.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.start))
                }
            }
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.history_training_days), style = MaterialTheme.typography.titleMedium)
        DayChips(enrollment.days) { d ->
            val days = if (d in enrollment.days) enrollment.days - d else enrollment.days + d
            if (days.isNotEmpty()) onChange(enrollment.copy(days = days))
        }
        ReminderRow(enrollment.reminderMinuteOfDay) { onChange(enrollment.copy(reminderMinuteOfDay = it)) }
        if (confirmLeave) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.misc_leave_plan_confirm, stringResource(planNameRes(plan.id))), Modifier.weight(1f))
                Button(onClick = onLeave) { Text(stringResource(R.string.series_leave_plan)) }
                TextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.workout_list_keep_it)) }
            }
        } else {
            TextButton(onClick = { confirmLeave = true }) { Text(if (status.finished) stringResource(R.string.plan_pick_another) else stringResource(R.string.plan_leave_this)) }
        }
    }
}

fun planNameRes(planId: String): Int = when (planId) {
    "walk-to-run" -> R.string.plan_walk_to_run_name
    "walking-habit" -> R.string.plan_walking_habit_name
    "hill-strength" -> R.string.plan_hill_strength_name
    "run-5k" -> R.string.plan_run_5k_name
    "run-10k" -> R.string.plan_run_10k_name
    "half-marathon" -> R.string.plan_half_marathon_name
    "marathon" -> R.string.plan_marathon_name
    else -> R.string.plan_walk_to_run_name
}

fun planDetailRes(planId: String): Int = when (planId) {
    "walk-to-run" -> R.string.plan_walk_to_run_detail
    "walking-habit" -> R.string.plan_walking_habit_detail
    "hill-strength" -> R.string.plan_hill_strength_detail
    "run-5k" -> R.string.plan_run_5k_detail
    "run-10k" -> R.string.plan_run_10k_detail
    "half-marathon" -> R.string.plan_half_marathon_detail
    "marathon" -> R.string.plan_marathon_detail
    else -> R.string.plan_walk_to_run_detail
}

/** Translates a plan session name like "Walk to run · Week 3, session 2" into the current locale. */
@Composable
fun planSessionText(sessionName: String): String {
    val planPart = sessionName.substringBefore(" · ", sessionName)
    val part = sessionName.substringAfter(" · ", sessionName)
    val match = Regex("Week (\\d+), session (\\d+)").find(part)
    val planName = com.ofit.protocol.TrainingPlans.ALL.firstOrNull { it.name == planPart }
        ?.let { stringResource(planNameRes(it.id)) } ?: planPart
    return if (match != null) "$planName · " + stringResource(R.string.plan_session_name, match.groupValues[1].toInt(), match.groupValues[2].toInt()) else planName
}
