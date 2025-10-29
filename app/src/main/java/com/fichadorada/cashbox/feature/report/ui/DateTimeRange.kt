@file:OptIn(ExperimentalMaterial3Api::class)

package com.fichadorada.cashbox.feature.report.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.widget.EditText
import android.widget.NumberPicker
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.text.SimpleDateFormat
import java.util.*
import com.fichadorada.cashbox.R

data class DateTimeRangeMs(val startMs: Long? = null, val endMs: Long? = null)
enum class Sheet { None, StartDate, StartTime, EndDate, EndTime }

@Composable
fun DateTimeRangeWheelField(
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    value: DateTimeRangeMs,
    onValueChange: (DateTimeRangeMs) -> Unit,
    label: String = "Periodo",
    tzId: String = "America/Asuncion",
    locale: Locale = Locale("es", "PY"),
) {
    val tz = remember(tzId) { TimeZone.getTimeZone(tzId) }
    val dateFmt = remember(locale, tz) {
        SimpleDateFormat("dd.MM.yyyy", locale).apply { timeZone = tz }
    }
    val timeFmt = remember(locale, tz) {
        SimpleDateFormat("HH:mm", locale).apply { timeZone = tz }
    }

    var start by remember { mutableLongStateOf(value.startMs ?: System.currentTimeMillis()) }
    var end by remember { mutableLongStateOf(value.endMs ?: System.currentTimeMillis()) }

    var sheet by remember { mutableStateOf(Sheet.None) }

    val view = LocalView.current
    val window = (view.context as? Activity)?.window

    fun close() {
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        sheet = Sheet.None
    }

    Column() {
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(
            Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LabeledChipsRow(
                title = "Start",
                dateText = dateFmt.format(Date(start)),
                timeText = timeFmt.format(Date(start)),
                onDateClick = { sheet = Sheet.StartDate },
                onTimeClick = { sheet = Sheet.StartTime },
                modifier = Modifier
            )
            Text("–")
            LabeledChipsRow(
                title = "End",
                dateText = dateFmt.format(Date(end)),
                timeText = timeFmt.format(Date(end)),
                onDateClick = { sheet = Sheet.EndDate },
                onTimeClick = { sheet = Sheet.EndTime },
                modifier = Modifier
            )
        }
    }

    if (sheet == Sheet.StartDate || sheet == Sheet.EndDate) {
        val current = if (sheet == Sheet.StartDate) start else end
        ModalBottomSheet(
            onDismissRequest = { close() },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DateWheel(
                currentMs = current,
                tz = tz,
                onChange = { ms ->
                    if (sheet == Sheet.StartDate) {
                        start = carryTime(from = start, toDate = ms, tz = tz)
                    } else {
                        end = carryTime(from = end, toDate = ms, tz = tz)
                    }
                }
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { close() }) { Text("Cancel") }
                Button(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { close() }) { Text("OK") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (sheet == Sheet.StartTime || sheet == Sheet.EndTime) {
        val current = if (sheet == Sheet.StartTime) start else end
        ModalBottomSheet(
            onDismissRequest = { close() },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            TimeWheel(
                currentMs = current,
                tz = tz,
                onChange = { ms ->
                    if (sheet == Sheet.StartTime) {
                        start = carryTime(toDate = start, from = ms, tz = tz)
                    } else {
                        end = carryTime(toDate = end, from = ms, tz = tz)
                    }
                }
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { close() }) { Text("Cancel") }
                Button(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    onClick = { close() }) { Text("OK") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    Column() {
        Button(
            enabled = !isDisabled,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            onClick = {
                val (a, b) = if (start <= end) start to end else end to start
                onValueChange(DateTimeRangeMs(a, b))
            }
        ) { Text(stringResource(R.string.accept)) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetButton(
                stringResource(R.string.today),
                modifier = Modifier.weight(1f),
                enabled = !isDisabled,
                onClick = {
                    val (s, e) = todayRange(tz)
                    start = s; end = e
                    onValueChange(DateTimeRangeMs(s, e))
                }
            )
            PresetButton(
                stringResource(R.string.yesterday),
                modifier = Modifier.weight(1f),
                enabled = !isDisabled,
                onClick = {
                    val (s, e) = yesterdayRange(tz)
                    start = s; end = e
                    onValueChange(DateTimeRangeMs(s, e))
                }
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetButton(
                stringResource(R.string.this_month),
                modifier = Modifier.weight(1f),
                enabled = !isDisabled,
                onClick = {
                    val (s, e) = thisMonthRange(tz)
                    start = s; end = e
                    onValueChange(DateTimeRangeMs(s, e))
                }
            )
            PresetButton(
                stringResource(R.string.past_month),
                modifier = Modifier.weight(1f),
                enabled = !isDisabled,
                onClick = {
                    val (s, e) = previousMonthRange(tz)
                    start = s; end = e
                    onValueChange(DateTimeRangeMs(s, e))
                }
            )
        }
    }
}

@Composable
fun DateTimeRangeWheelModal() {

}


@Composable
private fun PresetButton(
    text: String,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(text, maxLines = 1) }
}


@Composable
private fun LabeledChipsRow(
    modifier: Modifier,
    title: String,
    dateText: String,
    timeText: String,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                dateText,
                maxLines = 1,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onDateClick)
            )
            Text(
                timeText,
                maxLines = 1,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable(onClick = onTimeClick)
            )
        }
    }
}

/* ---------- Sheets content ---------- */

@Composable
private fun DateWheel(
    currentMs: Long,
    tz: TimeZone,
    onChange: (Long) -> Unit
) {
    val cal = remember(currentMs, tz) {
        Calendar.getInstance(tz).apply { timeInMillis = currentMs }
    }
    var year by remember { mutableIntStateOf(cal.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(cal.get(Calendar.MONTH)) }   // 0..11
    var day by remember { mutableIntStateOf(cal.get(Calendar.DAY_OF_MONTH)) }

    LaunchedEffect(year, month, day) {
        val c = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(
                Calendar.DAY_OF_MONTH,
                day.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH))
            )
        }
        onChange(c.timeInMillis)
    }

    val months = (1..12).map { it.toString().padStart(2, '0') }.toTypedArray()

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NumberPickerComposable(
            values = (1970..2100).map(Int::toString).toTypedArray(),
            value = year - 1970,
            onValueChange = { year = it + 1970 },
            modifier = Modifier.weight(1f)
        )
        NumberPickerComposable(
            values = months,
            value = month,
            onValueChange = { month = it },
            modifier = Modifier.weight(1f)
        )
        NumberPickerComposable(
            values = (1..31).map { it.toString().padStart(2, '0') }.toTypedArray(),
            value = day - 1,
            onValueChange = { day = it + 1 },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TimeWheel(
    currentMs: Long,
    tz: TimeZone,
    onChange: (Long) -> Unit
) {
    val cal =
        remember(currentMs, tz) { Calendar.getInstance(tz).apply { timeInMillis = currentMs } }
    var hour by remember { mutableIntStateOf(cal.get(Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableIntStateOf(cal.get(Calendar.MINUTE)) }

    LaunchedEffect(hour, minute) {
        val c = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        onChange(c.timeInMillis)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NumberPickerComposable(
            values = (0..23).map { it.toString().padStart(2, '0') }.toTypedArray(),
            value = hour,
            onValueChange = { hour = it },
            modifier = Modifier.weight(1f)
        )
        NumberPickerComposable(
            values = (0..59).map { it.toString().padStart(2, '0') }.toTypedArray(),
            value = minute,
            onValueChange = { minute = it },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NumberPickerComposable(
    values: Array<String>,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier
) {
    val color = MaterialTheme.colorScheme.onSurface.copy().toArgb()

    AndroidView(
        modifier = modifier.height(160.dp),
        factory = { ctx ->
            NumberPicker(ctx).apply {
                minValue = 0
                maxValue = values.lastIndex
                displayedValues = values
                wrapSelectorWheel = true
                setOnValueChangedListener { _, _, newVal -> onValueChange(newVal) }
                setNumberPickerTextColor(this, color)
                this.value = value
            }
        },
        update = { picker ->
            if (picker.displayedValues?.contentEquals(values) != true) {
                picker.minValue = 0
                picker.maxValue = values.lastIndex
                picker.displayedValues = values
            }
            if (picker.value != value) picker.value = value
        }
    )
}

/* ---------- utils ---------- */

private fun setNumberPickerTextColor(picker: NumberPicker, color: Int) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            picker.textColor = color
            return
        } else {
            val selectorWheelPaintField = picker.javaClass.getDeclaredField("mSelectorWheelPaint")
            selectorWheelPaintField.isAccessible = true
            val paint = selectorWheelPaintField.get(picker) as Paint
            paint.color = color

            for (i in 0 until picker.childCount) {
                val child = picker.getChildAt(i)
                if (child is EditText) {
                    child.setTextColor(color)
                    child.setHighlightColor(Color.TRANSPARENT)
                }
            }
            picker.invalidate()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun startOfDay(ms: Long, tz: TimeZone): Long =
    Calendar.getInstance(tz).apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private fun endOfDay(ms: Long, tz: TimeZone): Long =
    Calendar.getInstance(tz).apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis

private fun todayRange(tz: TimeZone): Pair<Long, Long> {
    val now = System.currentTimeMillis()
    val s = startOfDay(now, tz)
    val e = endOfDay(now, tz)
    return s to e
}

private fun yesterdayRange(tz: TimeZone): Pair<Long, Long> {
    val c = Calendar.getInstance(tz).apply { add(Calendar.DAY_OF_YEAR, -1) }
    val s = startOfDay(c.timeInMillis, tz)
    val e = endOfDay(c.timeInMillis, tz)
    return s to e
}

private fun thisMonthRange(tz: TimeZone): Pair<Long, Long> {
    val c = Calendar.getInstance(tz)
    val year = c.get(Calendar.YEAR)
    val month = c.get(Calendar.MONTH)
    val first = Calendar.getInstance(tz).apply {
        set(year, month, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val lastDay = c.getActualMaximum(Calendar.DAY_OF_MONTH)
    val last = Calendar.getInstance(tz).apply {
        set(year, month, lastDay, 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    return first to last
}

private fun previousMonthRange(tz: TimeZone): Pair<Long, Long> {
    val c = Calendar.getInstance(tz).apply { add(Calendar.MONTH, -1) }
    val year = c.get(Calendar.YEAR)
    val month = c.get(Calendar.MONTH)
    val first = Calendar.getInstance(tz).apply {
        set(year, month, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val lastDay = c.getActualMaximum(Calendar.DAY_OF_MONTH)
    val last = Calendar.getInstance(tz).apply {
        set(year, month, lastDay, 23, 59, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis
    return first to last
}

private fun carryTime(from: Long, toDate: Long, tz: TimeZone): Long {
    val f = Calendar.getInstance(tz).apply { timeInMillis = from }
    val d = Calendar.getInstance(tz)
        .apply { timeInMillis = toDate; set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
    d.set(Calendar.HOUR_OF_DAY, f.get(Calendar.HOUR_OF_DAY))
    d.set(Calendar.MINUTE, f.get(Calendar.MINUTE))
    return d.timeInMillis
}