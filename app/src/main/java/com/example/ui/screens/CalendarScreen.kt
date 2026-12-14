package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prefs.UserPreferences
import com.example.prayer.HijriCalendarHelper
import com.example.prayer.HijriDate
import com.example.prayer.IslamicEvent
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar

private data class CalendarDayCell(
    val masehiDay: Int,
    val masehiMonth: Int, // 1..12
    val masehiYear: Int,
    val dayOfWeek: Int,
    val hijri: HijriDate,
    val event: IslamicEvent?,
    val isToday: Boolean
)

@Composable
fun CalendarScreen(
    prefs: UserPreferences,
    onAdjustHijriOffset: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayedMonthZeroBased by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedMasehiDay by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

    val monthCells = remember(displayedYear, displayedMonthZeroBased, prefs.hijriOffsetDays) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sunday..6=Saturday
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<CalendarDayCell?>()
        repeat(firstDayOfWeek) { cells.add(null) }
        for (day in 1..maxDays) {
            val dayCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, displayedYear)
                set(Calendar.MONTH, displayedMonthZeroBased)
                set(Calendar.DAY_OF_MONTH, day)
            }
            val hijri = HijriCalendarHelper.gregorianToHijri(
                year = displayedYear,
                month = displayedMonthZeroBased + 1,
                day = day,
                offsetDays = prefs.hijriOffsetDays
            )
            val dow = dayCal.get(Calendar.DAY_OF_WEEK)
            val event = HijriCalendarHelper.getIslamicEvent(hijri, dow)
            val isToday = displayedYear == todayCal.get(Calendar.YEAR) &&
                displayedMonthZeroBased == todayCal.get(Calendar.MONTH) &&
                day == todayCal.get(Calendar.DAY_OF_MONTH)

            cells.add(
                CalendarDayCell(
                    masehiDay = day,
                    masehiMonth = displayedMonthZeroBased + 1,
                    masehiYear = displayedYear,
                    dayOfWeek = dow,
                    hijri = hijri,
                    event = event,
                    isToday = isToday
                )
            )
        }
        cells
    }

    val nonNullCells = remember(monthCells) { monthCells.filterNotNull() }
    val selectedCell = remember(nonNullCells, selectedMasehiDay) {
        nonNullCells.firstOrNull { it.masehiDay == selectedMasehiDay } ?: nonNullCells.first()
    }
    val hijriSpanLabel = remember(nonNullCells) {
        val first = nonNullCells.first().hijri
        val last = nonNullCells.last().hijri
        if (first.month == last.month) {
            "${first.monthName} ${first.year} H"
        } else {
            "${first.monthName} – ${last.monthName} ${last.year} H"
        }
    }

    val majorEventsInMonth = remember(nonNullCells) {
        nonNullCells.filter { it.event != null && it.event.isMajorHoliday }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 148.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kalender Hijriah & Masehi",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Penanggalan Ganda & Hari Besar Islam",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = {
                            displayedYear = todayCal.get(Calendar.YEAR)
                            displayedMonthZeroBased = todayCal.get(Calendar.MONTH)
                            selectedMasehiDay = todayCal.get(Calendar.DAY_OF_MONTH)
                        },
                        modifier = Modifier.testTag("calendar_today_button")
                    ) {
                        Icon(Icons.Filled.Today, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hari Ini")
                    }
                }
            }

            // Month Switcher & Dual Grid Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (displayedMonthZeroBased == 0) {
                                        displayedMonthZeroBased = 11
                                        displayedYear -= 1
                                    } else {
                                        displayedMonthZeroBased -= 1
                                    }
                                    selectedMasehiDay = 1
                                },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${HijriCalendarHelper.indonesianMasehiMonths[displayedMonthZeroBased]} $displayedYear",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = hijriSpanLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (displayedMonthZeroBased == 11) {
                                        displayedMonthZeroBased = 0
                                        displayedYear += 1
                                    } else {
                                        displayedMonthZeroBased += 1
                                    }
                                    selectedMasehiDay = 1
                                },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Weekday Headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HijriCalendarHelper.shortDayHeaders.forEachIndexed { idx, header ->
                                Text(
                                    text = header,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 5) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Calendar Rows (7 columns)
                        val rows = monthCells.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            rows.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (i in 0 until 7) {
                                        val cell = week.getOrNull(i)
                                        if (cell == null) {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.92f)
                                            )
                                        } else {
                                            val isSelected = cell.masehiDay == selectedCell.masehiDay
                                            CalendarGridCell(
                                                cell = cell,
                                                isSelected = isSelected,
                                                onClick = { selectedMasehiDay = cell.masehiDay },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Details Card
            item {
                val dayName = HijriCalendarHelper.indonesianDayNames[selectedCell.dayOfWeek - 1]
                val masehiMonthName = HijriCalendarHelper.indonesianMasehiMonths[selectedCell.masehiMonth - 1]
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = selectedCell.hijri.formatted,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "$dayName, ${selectedCell.masehiDay} $masehiMonthName ${selectedCell.masehiYear}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedCell.event != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.EventAvailable,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = selectedCell.event.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = selectedCell.event.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hijri Offset Calibration Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Koreksi Tanggal Hijriah",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sesuaikan dengan hasil rukyatul hilal Kemenag RI",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onAdjustHijriOffset((prefs.hijriOffsetDays - 1).coerceIn(-2, 2)) },
                                enabled = prefs.hijriOffsetDays > -2,
                                modifier = Modifier.testTag("hijri_offset_minus")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Kurangi 1 hari")
                            }
                            Text(
                                text = "${if (prefs.hijriOffsetDays > 0) "+" else ""}${prefs.hijriOffsetDays}h",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onAdjustHijriOffset((prefs.hijriOffsetDays + 1).coerceIn(-2, 2)) },
                                enabled = prefs.hijriOffsetDays < 2,
                                modifier = Modifier.testTag("hijri_offset_plus")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Tambah 1 hari")
                            }
                        }
                    }
                }
            }

            if (majorEventsInMonth.isNotEmpty()) {
                item {
                    Text(
                        text = "Peringatan Islam Bulan Ini",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(majorEventsInMonth.size) { index ->
                    val cell = majorEventsInMonth[index]
                    val ev = cell.event!!
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cell.masehiDay.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = ev.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${cell.hijri.formatted} • ${ev.description}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarGridCell(
    cell: CalendarDayCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val masehiColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        cell.dayOfWeek == Calendar.FRIDAY -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val hijriColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.secondary
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (cell.isToday && !isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        },
        modifier = modifier
            .aspectRatio(0.90f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = cell.masehiDay.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = masehiColor
            )
            Text(
                text = cell.hijri.day.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = hijriColor
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            cell.event?.isMajorHoliday == true -> MaterialTheme.colorScheme.secondary
                            cell.event != null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        }
                    )
            )
        }
    }
}
