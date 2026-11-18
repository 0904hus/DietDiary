package com.example.dietdiary.domain.logic

import com.example.dietdiary.domain.model.DateRange
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/**
 * 분석 기간 계산. now는 테스트에서 시간을 고정하기 위한 인자이고,
 * B는 생략하고 호출하면 된다 (기본값 = 현재 시각). 두 끝 포함.
 */
object PeriodRanges {

    /**
     * 월요일이 한 주의 시작.
     * weekOffset 0 = 이번 주 월요일 00:00 ~ now,
     * -1 = 지난주 월요일 00:00 ~ 지난주 일요일 23:59:59.999999999, -2 = 그 전주.
     */
    fun week(weekOffset: Int, now: LocalDateTime = LocalDateTime.now()): DateRange {
        val thisMonday = now.toLocalDate()
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay()
        val start = thisMonday.plusWeeks(weekOffset.toLong())
        val end = if (weekOffset == 0) now else start.plusWeeks(1).minusNanos(1)
        return DateRange(start, end)
    }

    /** 최근 1달 = 오늘을 포함한 30일. 시작 = 오늘 −29일 00:00, 끝 = now. */
    fun recent30(now: LocalDateTime = LocalDateTime.now()): DateRange =
        DateRange(now.toLocalDate().minusDays(29).atStartOfDay(), now)
}
