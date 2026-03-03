@file:OptIn(ExperimentalMaterial3Api::class)

package com.fichadorada.cashbox.feature.report.ui

import android.graphics.Paint
import android.os.Build
import android.widget.EditText
import android.widget.NumberPicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.ui.theme.CashboxTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class DateTimeRangeMs(val startMs: Long? = null, val endMs: Long? = null)
enum class Sheet { None, StartDate, StartTime, EndDate, EndTime }

@Preview
@Composable
fun DateTimeRangeWheelFieldPreview() {
    CashboxTheme() {
        Surface(
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateTimeRangeWheelField(
                    isDisabled = false,
                    value = DateTimeRangeMs(),
                    onValueChange = {}
                )
            }
        }
    }
}

@Composable
fun DateTimeRangeWheelField(
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false,
    value: DateTimeRangeMs,
    onValueChange: (DateTimeRangeMs) -> Unit,
    tzId: String = "America/Asuncion",
    locale: Locale = Locale("es", "PY"),
) {
    val tz = remember(tzId) { TimeZone.getTimeZone(tzId) }
    val dateFmt = remember(locale, tz) {
        SimpleDateFormat("dd MMM yyyy", locale).apply { timeZone = tz }
    }
    val timeFmt = remember(locale, tz) {
        SimpleDateFormat("HH:mm", locale).apply { timeZone = tz }
    }

    var start by remember { mutableLongStateOf(value.startMs ?: System.currentTimeMillis()) }
    var end by remember { mutableLongStateOf(value.endMs ?: System.currentTimeMillis()) }

    var sheet by remember { mutableStateOf(Sheet.None) }

    fun close() {
        sheet = Sheet.None
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DateTimeSelector(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.start),
                date = dateFmt.format(Date(start)),
                time = timeFmt.format(Date(start)),
                onDateClick = { if (!isDisabled) sheet = Sheet.StartDate },
                onTimeClick = { if (!isDisabled) sheet = Sheet.StartTime }
            )

            Column() {
                Spacer(Modifier.height(24.dp))
                Icon(
                    imageVector = Lucide.ArrowRight,
                    modifier = Modifier.size(16.dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outlineVariant
                )
            }

            DateTimeSelector(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.end),
                date = dateFmt.format(Date(end)),
                time = timeFmt.format(Date(end)),
                onDateClick = { if (!isDisabled) sheet = Sheet.EndDate },
                onTimeClick = { if (!isDisabled) sheet = Sheet.EndTime }
            )
        }

        Column() {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetChip(
                    label = stringResource(R.string.today),
                    modifier = Modifier.weight(1f),
                    enabled = !isDisabled,
                    onClick = {
                        val (s, e) = todayRange(tz)
                        start = s; end = e
                        onValueChange(DateTimeRangeMs(s, e))
                    }
                )
                PresetChip(
                    label = stringResource(R.string.yesterday),
                    modifier = Modifier.weight(1f),
                    enabled = !isDisabled,
                    onClick = {
                        val (s, e) = yesterdayRange(tz)
                        start = s; end = e
                        onValueChange(DateTimeRangeMs(s, e))
                    }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetChip(
                    label = stringResource(R.string.this_month),
                    modifier = Modifier.weight(1f),
                    enabled = !isDisabled,
                    onClick = {
                        val (s, e) = thisMonthRange(tz)
                        start = s; end = e
                        onValueChange(DateTimeRangeMs(s, e))
                    }
                )
                PresetChip(
                    label = stringResource(R.string.past_month),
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

        Button(
            enabled = !isDisabled,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            onClick = {
                val (a, b) = if (start <= end) start to end else end to start
                onValueChange(DateTimeRangeMs(a, b))
            }
        ) {
            Text(stringResource(R.string.accept))
        }
    }

    if (sheet != Sheet.None) {
        val current = when (sheet) {
            Sheet.StartDate, Sheet.StartTime -> start
            Sheet.EndDate, Sheet.EndTime -> end
            else -> 0L
        }

        ModalBottomSheet(
            onDismissRequest = { close() },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = when (sheet) {
                        Sheet.StartDate, Sheet.EndDate -> stringResource(R.string.select_date)
                        else -> stringResource(R.string.select_time)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )

                if (sheet == Sheet.StartDate || sheet == Sheet.EndDate) {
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
                } else {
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
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        onClick = { close() }
                    ) { Text(stringResource(R.string.cancel)) }
                    Button(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium,
                        onClick = { close() }
                    ) { Text(stringResource(R.string.confirm)) }
                }
            }
        }
    }
}

@Composable
private fun DateTimeSelector(
    modifier: Modifier = Modifier,
    label: String,
    date: String,
    time: String,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = MaterialTheme.shapes.medium,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                SelectorItem(
                    icon = Lucide.Calendar,
                    text = date,
                    onClick = onDateClick
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                SelectorItem(
                    icon = Lucide.Clock,
                    text = time,
                    onClick = onTimeClick
                )
            }
        }
    }
}

@Composable
private fun SelectorItem(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    modifier: Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(
                alpha = 0.5f
            ),
            maxLines = 1
        )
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
            modifier = Modifier.weight(1.2f)
        )
        NumberPickerComposable(
            values = months,
            value = month,
            onValueChange = { month = it },
            modifier = Modifier.weight(0.8f)
        )
        NumberPickerComposable(
            values = (1..31).map { it.toString().padStart(2, '0') }.toTypedArray(),
            value = day - 1,
            onValueChange = { day = it + 1 },
            modifier = Modifier.weight(0.8f)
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
    val color = MaterialTheme.colorScheme.onSurface.toArgb()

    AndroidView(
        modifier = modifier.height(180.dp),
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
                    child.setHighlightColor(android.graphics.Color.TRANSPARENT)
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