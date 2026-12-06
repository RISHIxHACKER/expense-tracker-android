package com.rishi.expensetracker.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtils {

    private val dayHeaderFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
    private val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun yesterdayEpochDay(): Long = LocalDate.now().minusDays(1).toEpochDay()

    fun currentYearMonth(): YearMonth = YearMonth.now()

    fun monthKey(yearMonth: YearMonth): String =
        "%04d-%02d".format(Locale.US, yearMonth.year, yearMonth.monthValue)

    fun monthRangeEpochDays(yearMonth: YearMonth): Pair<Long, Long> {
        val start = yearMonth.atDay(1).toEpochDay()
        val end = yearMonth.atEndOfMonth().toEpochDay()
        return start to end
    }

    fun currentWeekRangeEpochDays(today: LocalDate = LocalDate.now()): Pair<Long, Long> {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)
        return monday.toEpochDay() to sunday.toEpochDay()
    }

    fun formatDayHeader(
        epochDay: Long,
        todayLabel: String,
        yesterdayLabel: String,
        today: LocalDate = LocalDate.now()
    ): String {
        val date = LocalDate.ofEpochDay(epochDay)
        return when (date) {
            today -> todayLabel
            today.minusDays(1) -> yesterdayLabel
            else -> date.format(dayHeaderFormatter)
        }
    }

    fun formatShortDate(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(shortDateFormatter)

    fun formatIsoDate(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(isoDateFormatter)

    fun formatMonthYear(yearMonth: YearMonth): String =
        yearMonth.format(monthYearFormatter)

    fun epochDayToUtcMillis(epochDay: Long): Long =
        LocalDate.ofEpochDay(epochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

    fun utcMillisToEpochDay(millis: Long): Long =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .toEpochDay()

    fun formatTimestampForCsv(epochMillis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.US)
            .withZone(ZoneId.systemDefault())
        return formatter.format(Instant.ofEpochMilli(epochMillis))
    }
}
