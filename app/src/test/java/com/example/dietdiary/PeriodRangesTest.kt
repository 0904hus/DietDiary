package com.example.dietdiary

import com.example.dietdiary.domain.logic.PeriodRanges
import com.example.dietdiary.domain.model.DateRange
import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

/** now를 고정해 기간 경계를 검증한다 (명세서 테스트 12, 20, 22번 포함). 두 끝은 포함. */
class PeriodRangesTest {

    private fun at(y: Int, m: Int, d: Int, h: Int = 0, min: Int = 0, s: Int = 0, nano: Int = 0) =
        LocalDateTime.of(y, m, d, h, min, s, nano)

    private fun sundayEnd(y: Int, m: Int, d: Int) = at(y, m, d, 23, 59, 59, 999_999_999)

    // 2026-12-15는 화요일
    private val now = at(2026, 12, 15, 12, 0)

    // ---------- 최근 30일 ----------

    @Test
    fun 최근30일은_오늘_빼기_29일_0시부터_now까지() {
        assertEquals(DateRange(at(2026, 11, 16), now), PeriodRanges.recent30(now))
    }

    @Test
    fun 최근30일은_오늘을_포함해_정확히_30일() {
        val range = PeriodRanges.recent30(now)
        val days = generateSequence(range.start.toLocalDate()) { it.plusDays(1) }
            .takeWhile { !it.isAfter(range.end.toLocalDate()) }
            .count()
        assertEquals(30, days)
    }

    @Test
    fun 최근30일은_자정_직후여도_시작은_29일_전_0시() {
        val midnight = at(2026, 12, 15, 0, 0)
        assertEquals(DateRange(at(2026, 11, 16), midnight), PeriodRanges.recent30(midnight))
    }

    @Test
    fun 최근30일은_해와_윤년_2월을_넘어도_맞다() {
        assertEquals(at(2025, 12, 3), PeriodRanges.recent30(at(2026, 1, 1, 9, 0)).start)
        assertEquals(at(2028, 2, 1), PeriodRanges.recent30(at(2028, 3, 1, 9, 0)).start)  // 2028년 2월은 29일
    }

    // ---------- 이번 주 ----------

    @Test
    fun 이번주는_이번_월요일_0시부터_now까지() {
        assertEquals(DateRange(at(2026, 12, 14), now), PeriodRanges.week(0, now))
    }

    @Test
    fun 월요일_0시면_시작과_끝이_같다() {
        val monday = at(2026, 12, 14)
        assertEquals(DateRange(monday, monday), PeriodRanges.week(0, monday))
    }

    @Test
    fun 일요일_밤이면_그_주_월요일이_시작() {
        val sundayNight = sundayEnd(2026, 12, 20)
        assertEquals(DateRange(at(2026, 12, 14), sundayNight), PeriodRanges.week(0, sundayNight))
    }

    @Test
    fun 요일마다_이번주_시작은_항상_월요일_0시() {
        (14..20).forEach { day ->
            val start = PeriodRanges.week(0, at(2026, 12, day, 15, 30)).start
            assertEquals(at(2026, 12, 14), start)
            assertEquals(DayOfWeek.MONDAY, start.dayOfWeek)
        }
    }

    // ---------- 지난주 ----------

    @Test
    fun 지난주는_지난_월요일_0시부터_일요일_23시59분59초999999999까지() {
        assertEquals(DateRange(at(2026, 12, 7), sundayEnd(2026, 12, 13)), PeriodRanges.week(-1, now))
    }

    @Test
    fun 지난주_끝은_이번주_시작_1나노초_전() {
        val last = PeriodRanges.week(-1, now)
        val current = PeriodRanges.week(0, now)
        assertEquals(current.start.minusNanos(1), last.end)
    }

    @Test
    fun 그_전주도_월요일부터_일요일까지_7일() {
        assertEquals(DateRange(at(2026, 11, 30), sundayEnd(2026, 12, 6)), PeriodRanges.week(-2, now))
    }

    @Test
    fun 지난주가_해를_넘어도_맞다() {
        // 2027-01-01은 금요일 → 이번 주 2026-12-28(월), 지난주 2026-12-21 ~ 2026-12-27
        assertEquals(
            DateRange(at(2026, 12, 21), sundayEnd(2026, 12, 27)),
            PeriodRanges.week(-1, at(2027, 1, 1, 10, 0)),
        )
    }
}
