@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dietdiary.ui.list

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dietdiary.AppContainer
import com.example.dietdiary.domain.model.DailySummary
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.ui.f1
import com.example.dietdiary.ui.label
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ListViewModel(repo: MealRepository = AppContainer.mealRepository) : ViewModel() {
    val meals: StateFlow<List<MealEntry>> = repo.observeMeals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val summaries: StateFlow<List<DailySummary>> = repo.observeDailySummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@Composable
fun ListScreen(onAdd: () -> Unit, onOpen: (Long) -> Unit, onAnalysis: () -> Unit, vm: ListViewModel = viewModel()) {
    val meals by vm.meals.collectAsStateWithLifecycle()
    val summaries by vm.summaries.collectAsStateWithLifecycle()
    val mealsByDate = meals.groupBy { it.dateTime.toLocalDate() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("식단 일기") }, actions = { TextButton(onClick = onAnalysis) { Text("분석") } }) },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = onAdd, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) { Text("식사 기록하기") } },
    ) { padding ->
        if (summaries.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    "아직 기록이 없어요.\n아래 '식사 기록하기' 버튼으로\n첫 식사를 기록해 보세요.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            // 아래쪽은 기록 버튼(FAB)이 마지막 항목을 가리지 않게 넉넉히 비운다
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            summaries.forEach { day ->
                item(key = day.date.toString()) { DayHeader(day) }
                items(mealsByDate[day.date].orEmpty(), key = { it.id }) { MealRow(it, onClick = { onOpen(it.id) }) }
            }
        }
    }
}

@Composable
private fun DayHeader(day: DailySummary) {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp).semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(day.date.format(DateTimeFormatter.ofPattern("M월 d일 (E)", Locale.KOREAN)), style = MaterialTheme.typography.titleMedium)
        Text(
            "${day.kcal.f1()}kcal · ${day.mealCount}끼",
            Modifier.background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun MealRow(meal: MealEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("mealCard"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PhotoBox(meal.photoUri, 56.dp)
            Column(Modifier.padding(horizontal = 16.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${meal.mealType.label} · ${meal.dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}", style = MaterialTheme.typography.titleMedium)
                Text(
                    meal.items.joinToString { it.foodName },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text("${meal.nutrients.kcal.f1()}kcal", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/** 식사 사진 썸네일. 사진이 없거나 못 읽으면 회색 칸에 그릇 그림만 보여준다 (꾸밈이라 화면 낭독기는 건너뛴다). */
@Composable
fun PhotoBox(photoUri: String?, size: Dp) {
    val context = LocalContext.current
    val maxPx = with(LocalDensity.current) { size.roundToPx() }
    val image by produceState<ImageBitmap?>(null, photoUri) {
        value = photoUri?.let { withContext(Dispatchers.IO) { loadThumbnail(context, it, maxPx) } }
    }
    Box(
        Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val img = image
        if (img != null) {
            Image(img, contentDescription = "식사 사진", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text("🍽", Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/**
 * 주소(content://, file://, 파일 경로)에서 사진을 칸 크기에 맞게 줄여 읽는다. 못 읽으면 null.
 * 카메라 사진이 옆으로 눕지 않게 EXIF 회전을 적용한다.
 */
private fun loadThumbnail(context: Context, uri: String, maxPx: Int): ImageBitmap? = runCatching {
    val open = {
        if (uri.startsWith("/")) File(uri).inputStream()
        else requireNotNull(context.contentResolver.openInputStream(Uri.parse(uri)))
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    open().use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= maxPx && bounds.outHeight / (sample * 2) >= maxPx) sample *= 2
    open().use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
        ?.let { rotate(it, runCatching { open().use(::exifDegrees) }.getOrDefault(0f)) }
        ?.asImageBitmap()
}.getOrNull()

private fun exifDegrees(input: InputStream): Float =
    when (ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

private fun rotate(bitmap: Bitmap, degrees: Float): Bitmap =
    if (degrees == 0f) bitmap
    else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(degrees) }, true)
