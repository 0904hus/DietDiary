@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)

package com.example.dietdiary.ui.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = offset != null, onClick = { if (offset == null) vm.weekOffset.value = 0 }, label = { Text("주간") })
                FilterChip(selected = offset == null, onClick = { vm.weekOffset.value = null }, label = { Text("최근 30일") })
            }
            offset?.let { week ->
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    TextButton(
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
                    TextButton(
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

    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("총 ${a.kcal.totalKcal.f1()}kcal", style = MaterialTheme.typography.headlineSmall)
            Text(
                "하루 평균 ${a.kcal.avgKcalPerDay.f1()}kcal · 기록한 날 ${a.kcal.recordedDays}일",
                Modifier.testTag("avgKcal"),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }

    Text("끼니별 영양소", Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    Text("하루 평균은 기록한 날 수로 나눈 값이에요.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    MealType.entries.forEach { type ->
        MealTypeCard(type, a.byType.getValue(type), a.kcal.totalKcal)
    }
}

@Composable
private fun MealTypeCard(type: MealType, stats: MealTypeStats, totalKcal: Double) {
    val kcal = stats.total.kcal
    val share = if (totalKcal > 0) kcal / totalKcal else 0.0
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(type.label, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Text("${kcal.f1()}kcal (${(share * 100).f1()}%)", style = MaterialTheme.typography.titleSmall)
            }
            LinearProgressIndicator(progress = { share.toFloat() }, modifier = Modifier.fillMaxWidth())
            Text("합계", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(stats.total.summary(), Modifier.testTag("total_${type.name}"), style = MaterialTheme.typography.bodyMedium)
            Text("하루 평균", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(stats.avgPerRecordedDay.summary(), Modifier.testTag("avg_${type.name}"), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
