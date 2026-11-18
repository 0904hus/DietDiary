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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PhotoBox(meal.photoUri, 96.dp)
            Column {
                Text(meal.mealType.label, style = MaterialTheme.typography.titleLarge)
                Text(meal.dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd (E) HH:mm", Locale.KOREAN)))
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("총 ${meal.nutrients.kcal.f1()}kcal", style = MaterialTheme.typography.headlineSmall)
                Text(meal.nutrients.summary(), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Text("먹은 음식", style = MaterialTheme.typography.titleMedium)
        meal.items.forEachIndexed { i, item ->
            if (i > 0) HorizontalDivider()
            Column {
                Row(Modifier.fillMaxWidth()) {
                    Text("${item.foodName} ${item.amountG.f1()}g", Modifier.weight(1f))
                    Text("${item.nutrients.kcal.f1()}kcal")
                }
                Text(item.nutrients.summary(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
