@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dietdiary.ui.detail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.dietdiary.ui.HeroCard
import com.example.dietdiary.ui.MacroBar
import com.example.dietdiary.ui.MacroLegend
import com.example.dietdiary.ui.MealBadge
import com.example.dietdiary.ui.OnHero
import com.example.dietdiary.ui.OnHeroSub
import com.example.dietdiary.ui.unitString
import com.example.dietdiary.ui.theme.cardBorder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dietdiary.AppContainer
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.ui.f1
import com.example.dietdiary.ui.label
import com.example.dietdiary.ui.list.PhotoBox
import com.example.dietdiary.ui.summary
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(id: Long, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    val repo = AppContainer.mealRepository
    // 수정 후 돌아왔을 때 바로 반영되도록 getMeal 대신 observeMeals에서 꺼낸다
    val meal by remember(id) { repo.observeMeals().map { list -> list.firstOrNull { it.id == id } } }
        .collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("식사 상세") },
                navigationIcon = { TextButton(shape = MaterialTheme.shapes.small, onClick = onBack) { Text("뒤로") } },
                actions = {
                    TextButton(shape = MaterialTheme.shapes.small, onClick = { onEdit(id) }, enabled = meal != null) { Text("수정") }
                    TextButton(shape = MaterialTheme.shapes.small, onClick = { confirmDelete = true }, enabled = meal != null) {
                        Text("삭제", color = MaterialTheme.colorScheme.error)
                    }
                },
            )
        },
        modifier = Modifier.testTag("detailScreen"),
    ) { padding ->
        meal?.let { MealDetail(it, Modifier.padding(padding)) }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("기록을 삭제할까요?") },
            text = { Text("삭제한 기록은 되돌릴 수 없어요.") },
            confirmButton = {
                TextButton(shape = MaterialTheme.shapes.small, onClick = {
                    confirmDelete = false
                    scope.launch {
                        repo.deleteMeal(id)
                        onBack()
                    }
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(shape = MaterialTheme.shapes.small, onClick = { confirmDelete = false }) { Text("취소") } },
        )
    }
}

@Composable
private fun MealDetail(meal: MealEntry, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MealBadge(meal.mealType, 48.dp, background = Color.White.copy(alpha = 0.2f))
                Column(Modifier.padding(start = 12.dp)) {
                    Text(meal.mealType.label, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = OnHero)
                    Text(
                        meal.dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd (E) HH:mm", Locale.KOREAN)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnHeroSub,
                    )
                }
            }
            Text(
                unitString(meal.nutrients.kcal.f1(), "kcal", OnHeroSub),
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.displaySmall,
                color = OnHero,
            )
            MacroBar(meal.nutrients, Modifier.padding(top = 4.dp), track = Color.White.copy(alpha = 0.25f))
            MacroLegend(meal.nutrients, textColor = OnHero, subColor = OnHeroSub)
        }

        // 사진이 없는 기록은 빈 칸 대신 아무것도 보여주지 않는다
        if (meal.photoUri != null) PhotoBox(meal.photoUri, 160.dp, meal.mealType)

        Text("먹은 음식 ${meal.items.size}가지", Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            border = cardBorder(),
        ) {
            meal.items.forEachIndexed { i, item ->
                if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(item.foodName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${item.amountG.f1()}g",
                            Modifier.padding(start = 8.dp).weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            unitString(item.nutrients.kcal.f1(), "kcal", MaterialTheme.colorScheme.onSurfaceVariant),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    MacroBar(item.nutrients, height = 6.dp)
                    Text(item.nutrients.summary(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
