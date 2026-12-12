@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)

package com.example.dietdiary.ui.analysis

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.ui.Donut
import com.example.dietdiary.ui.HeroCard
import com.example.dietdiary.ui.MacroBar
import com.example.dietdiary.ui.MacroLegend
import com.example.dietdiary.ui.MealBadge
import com.example.dietdiary.ui.OnHero
import com.example.dietdiary.ui.OnHeroSub
import com.example.dietdiary.ui.emoji
import com.example.dietdiary.ui.tint
import com.example.dietdiary.ui.unitString
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.example.dietdiary.ui.theme.cardBorder
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dietdiary.AppContainer
import com.example.dietdiary.domain.logic.PeriodRanges
import com.example.dietdiary.domain.model.DateRange
import com.example.dietdiary.domain.model.KcalStats
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.MealTypeStats
import com.example.dietdiary.domain.repository.FoodRepository
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.ui.f1
import com.example.dietdiary.ui.label
import com.example.dietdiary.ui.summary
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Analysis(val range: DateRange, val kcal: KcalStats, val byType: Map<MealType, MealTypeStats>)

class AnalysisViewModel(
    mealRepo: MealRepository = AppContainer.mealRepository,
    foodRepo: FoodRepository = AppContainer.foodRepository,
) : ViewModel() {
    /** 주 이동 값(0 = 이번 주, -1 = 지난주). null이면 최근 30일 */
    val weekOffset = MutableStateFlow<Int?>(0)

    /** 기간이나 기록이 바뀌면 다시 계산한다. null이면 불러오는 중 */
    val analysis: StateFlow<Analysis?> = combine(weekOffset, mealRepo.observeMeals()) { offset, _ -> offset }
        .mapLatest { offset ->
            val range = if (offset == null) PeriodRanges.recent30() else PeriodRanges.week(offset)
            Analysis(range, mealRepo.kcalStats(range), mealRepo.nutrientsByMealType(range))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var source by mutableStateOf("")
        private set

    init {
        // 첫 호출이 foods.json을 읽으므로 IO에서 불러온다
        viewModelScope.launch { source = withContext(Dispatchers.IO) { foodRepo.sourceText() } }
    }
}

@Composable
fun AnalysisScreen(onBack: () -> Unit, vm: AnalysisViewModel = viewModel()) {
    val offset by vm.weekOffset.collectAsStateWithLifecycle()
    val analysis by vm.analysis.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("식사 분석") },
                navigationIcon = { TextButton(shape = MaterialTheme.shapes.small, onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 기간 전환은 두 칸짜리 세그먼트 토글로 (inspo 참고: Daybridge 월간/연간 토글)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = offset != null,
                    onClick = { if (offset == null) vm.weekOffset.value = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2, MaterialTheme.shapes.small),
                ) { Text("주간") }
                SegmentedButton(
                    selected = offset == null,
                    onClick = { vm.weekOffset.value = null },
                    shape = SegmentedButtonDefaults.itemShape(1, 2, MaterialTheme.shapes.small),
                ) { Text("최근 30일") }
            }
            offset?.let { week ->
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    TextButton(shape = MaterialTheme.shapes.small, 
                        onClick = { vm.weekOffset.value = week - 1 },
                        modifier = Modifier.semantics { contentDescription = "이전 주 보기" },
                    ) { Text("< 이전 주") }
                    Text(
                        when (week) {
                            0 -> "이번 주"
                            -1 -> "지난주"
                            else -> "${-week}주 전"
                        },
                        // 주를 옮기면 화면 낭독기가 바뀐 주를 읽어 준다
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(shape = MaterialTheme.shapes.small, 
                        onClick = { vm.weekOffset.value = week + 1 },
                        enabled = week < 0,
                        modifier = Modifier.semantics { contentDescription = "다음 주 보기" },
                    ) { Text("다음 주 >") }
                }
            }
            analysis?.let { AnalysisContent(it) }
            Text(
                "영양 데이터 출처: ${vm.source}",
                Modifier.testTag("dataSource"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val dateFormat = DateTimeFormatter.ofPattern("yyyy.MM.dd")

@Composable
private fun AnalysisContent(a: Analysis) {
    Text(
        "${a.range.start.format(dateFormat)} ~ ${a.range.end.format(dateFormat)}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (a.kcal.recordedDays == 0) {
        Text(
            "이 기간에는 기록이 없어요.",
            Modifier.fillMaxWidth().padding(vertical = 48.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        return
    }

    // 핵심 숫자는 크게, 라벨은 작게 (inspo 참고: Bevel 지표 카드)
    HeroCard {
        Text("총 열량", style = MaterialTheme.typography.labelLarge, color = OnHeroSub)
        Text(
            unitString(a.kcal.totalKcal.f1(), "kcal", OnHeroSub),
            Modifier.testTag("totalKcal"),
            style = MaterialTheme.typography.displaySmall,
            color = OnHero,
        )
        val sum = a.byType.values.map { it.total }
        val all = Nutrients(sum.sumOf { it.carbs }, sum.sumOf { it.protein }, sum.sumOf { it.fat })
        MacroBar(all, Modifier.padding(top = 8.dp), track = Color.White.copy(alpha = 0.25f))
        MacroLegend(all, textColor = OnHero, subColor = OnHeroSub)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatTile("하루 평균", a.kcal.avgKcalPerDay.f1(), "kcal", "avgKcal", Modifier.weight(1f))
        StatTile("기록한 날", "${a.kcal.recordedDays}", "일", "recordedDays", Modifier.weight(1f))
    }

    MealShareCard(a)

    Text("끼니별 영양소", Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Text("하루 평균은 기록한 날 수로 나눈 값이에요.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    MealType.entries.forEach { type ->
        MealTypeCard(type, a.byType.getValue(type), a.kcal.totalKcal)
    }
}

/** 끼니별 열량 비율: 왼쪽 도넛 차트, 오른쪽 끼니별 % 범례 */
@Composable
private fun MealShareCard(a: Analysis) {
    val total = a.kcal.totalKcal
    val top = MealType.entries.maxBy { a.byType.getValue(it).total.kcal }
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = cardBorder(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("끼니별 열량 비율", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
                    Donut(MealType.entries.map { a.byType.getValue(it).total.kcal.toFloat() to it.tint }, Modifier.fillMaxSize())
                    // 가운데: 가장 많이 먹은 끼니
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(top.emoji, style = MaterialTheme.typography.titleLarge)
                        Text(top.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(Modifier.padding(start = 20.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MealType.entries.forEach { type ->
                        val share = if (total > 0) a.byType.getValue(type).total.kcal / total * 100 else 0.0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).background(type.tint, RoundedCornerShape(2.dp)))
                            Text(type.label, Modifier.padding(start = 8.dp).weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text("${share.f1()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

/** 라벨 + 큰 숫자 + 작은 단위. 숫자와 단위는 한 Text라서 "530.0kcal"처럼 이어 읽힌다. */
@Composable
private fun StatTile(label: String, value: String, unit: String, tag: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest), border = cardBorder()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                unitString(value, unit, MaterialTheme.colorScheme.onSurfaceVariant),
                Modifier.testTag(tag),
                style = MaterialTheme.typography.headlineSmall,
            )
        }
    }
}

@Composable
private fun MealTypeCard(type: MealType, stats: MealTypeStats, totalKcal: Double) {
    val kcal = stats.total.kcal
    val share = if (totalKcal > 0) kcal / totalKcal else 0.0
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = cardBorder(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MealBadge(type, 36.dp)
                Text(type.label, Modifier.padding(start = 12.dp).weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${kcal.f1()}kcal (${(share * 100).f1()}%)", style = MaterialTheme.typography.titleSmall)
            }
            LinearProgressIndicator(
                progress = { share.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = type.tint,
                trackColor = type.tint.copy(alpha = 0.16f),
                strokeCap = StrokeCap.Butt,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Text("합계", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(stats.total.summary(), Modifier.testTag("total_${type.name}"), style = MaterialTheme.typography.bodyMedium)
            Text("하루 평균", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(stats.avgPerRecordedDay.summary(), Modifier.testTag("avg_${type.name}"), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
