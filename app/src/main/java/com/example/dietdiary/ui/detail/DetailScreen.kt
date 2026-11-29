@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dietdiary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
                navigationIcon = { TextButton(onClick = onBack) { Text("뒤로") } },
                actions = {
                    TextButton(onClick = { onEdit(id) }, enabled = meal != null) { Text("수정") }
                    TextButton(onClick = { confirmDelete = true }, enabled = meal != null) {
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
                TextButton(onClick = {
                    confirmDelete = false
                    scope.launch {
                        repo.deleteMeal(id)
                        onBack()
                    }
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("취소") } },
        )
    }
}

@Composable
private fun MealDetail(meal: MealEntry, modifier: Modifier) {
    Column(
        modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // 사진이 없는 기록은 빈 회색 칸 대신 글자만 보여준다
            if (meal.photoUri != null) PhotoBox(meal.photoUri, 120.dp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(meal.mealType.label, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text(
                    meal.dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd (E) HH:mm", Locale.KOREAN)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("총 ${meal.nutrients.kcal.f1()}kcal", style = MaterialTheme.typography.headlineSmall)
                Text(meal.nutrients.summary(), style = MaterialTheme.typography.bodyLarge)
            }
        }

        Text("먹은 음식", Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Column {
            meal.items.forEachIndexed { i, item ->
                if (i > 0) HorizontalDivider()
                Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text("${item.foodName} ${item.amountG.f1()}g", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                        Text("${item.nutrients.kcal.f1()}kcal", style = MaterialTheme.typography.bodyLarge)
                    }
                    Text(item.nutrients.summary(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
