@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dietdiary.ui.input

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.example.dietdiary.ui.list.PhotoBox
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dietdiary.AppContainer
import com.example.dietdiary.domain.logic.NutrientCalculator
import com.example.dietdiary.domain.model.Food
import com.example.dietdiary.domain.model.MealEntry
import com.example.dietdiary.domain.model.MealItem
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients
import com.example.dietdiary.domain.repository.FoodRepository
import com.example.dietdiary.domain.repository.MealRepository
import com.example.dietdiary.domain.repository.PhotoStore
import com.example.dietdiary.ui.f1
import com.example.dietdiary.ui.label
import com.example.dietdiary.ui.summary
import java.io.IOException
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InputViewModel(
    private val foodRepo: FoodRepository = AppContainer.foodRepository,
    private val mealRepo: MealRepository = AppContainer.mealRepository,
    private val photoStore: PhotoStore = AppContainer.photoStore,
) : ViewModel() {
    var dateTime by mutableStateOf(LocalDateTime.now().withSecond(0).withNano(0))
    var mealType by mutableStateOf(MealType.LUNCH)
    var photoUri by mutableStateOf<String?>(null)
    var amountText by mutableStateOf("")
    var query by mutableStateOf("")
        private set
    var results by mutableStateOf<List<Food>>(emptyList())
        private set
    var selectedFood by mutableStateOf<Food?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    val items = mutableStateListOf<MealItem>()
    private var searchJob: Job? = null

    /** 영양 데이터 출처 (과제 요구: 앱에 보이기). 첫 호출이 foods.json을 읽으므로 IO에서 불러온다 */
    var source by mutableStateOf("")
        private set

    init {
        viewModelScope.launch { source = withContext(Dispatchers.IO) { foodRepo.sourceText() } }
    }

    private val amountG: Double? get() = amountText.toDoubleOrNull()?.takeIf { it > 0 }

    /** 지금 고른 음식 + 섭취량의 영양소 미리보기 */
    val preview: Nutrients?
        get() {
            val food = selectedFood ?: return null
            return amountG?.let { foodRepo.calculate(food, it) }
        }

    val total: Nutrients get() = NutrientCalculator.sum(items.map { it.nutrients })

    fun onQueryChange(q: String) {
        query = q
        selectedFood = null
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            results = if (q.isBlank()) emptyList() else foodRepo.search(q)
        }
    }

    fun selectFood(food: Food) {
        selectedFood = food
        query = food.name
        results = emptyList()
    }

    fun addItem() {
        val food = selectedFood ?: return
        val amount = amountG ?: return
        items += MealItem(food.name, amount, foodRepo.calculate(food, amount))
        selectedFood = null
        query = ""
        amountText = ""
    }

    /** 수정 중인 기록 id. null이면 새 기록 */
    var editId by mutableStateOf<Long?>(null)
        private set
    private var originalPhoto: String? = null

    /** 수정 모드: 기존 기록을 불러와 채운다 (화면 회전 등으로 다시 불려도 한 번만) */
    fun load(id: Long) {
        if (editId == id) return
        editId = id
        viewModelScope.launch {
            val meal = mealRepo.getMeal(id) ?: return@launch
            dateTime = meal.dateTime
            mealType = meal.mealType
            photoUri = meal.photoUri
            originalPhoto = meal.photoUri
            items.clear()
            items += meal.items
        }
    }

    /** 같은 음식의 양만 바꿀 때: 기존 nutrients × 새 양 ÷ 기존 양 (명세 '양 수정 규칙') */
    fun updateAmount(index: Int, newAmount: Double) {
        if (newAmount <= 0) return
        val item = items[index]
        val r = newAmount / item.amountG
        items[index] = item.copy(
            amountG = newAmount,
            nutrients = Nutrients(item.nutrients.carbs * r, item.nutrients.protein * r, item.nutrients.fat * r),
        )
    }

    /** 저장 중(성공 후 화면이 닫힐 때까지 포함)에 다시 눌러 기록이 두 번 생기는 것을 막는다 */
    var saving by mutableStateOf(false)
        private set

    fun save(onDone: () -> Unit) {
        if (saving) return
        if (items.isEmpty()) {
            error = "음식을 하나 이상 담아주세요"
            return
        }
        saving = true
        viewModelScope.launch {
            var newPhoto: String? = null
            try {
                // 새로 고른 사진만 앱 저장소로 복사한다 (기존 사진은 이미 복사된 주소)
                val savedPhoto = photoUri?.let {
                    if (it == originalPhoto) it else photoStore.save(it).also { p -> newPhoto = p }
                }
                val entry = MealEntry(dateTime = dateTime, photoUri = savedPhoto, mealType = mealType, items = items.toList())
                val id = editId
                if (id == null) mealRepo.addMeal(entry) else mealRepo.updateMeal(entry.copy(id = id))
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // 기록 저장에 실패하면 방금 복사한 사진은 쓰는 곳이 없으므로 지운다
                newPhoto?.let { runCatching { photoStore.delete(it) } }
                saving = false
                error = when (e) {
                    is IOException -> "사진을 불러오지 못했어요"
                    is IllegalArgumentException -> "기록을 찾을 수 없어요. 이미 지워졌을 수 있어요"
                    else -> "저장하지 못했어요. 다시 시도해 주세요"  // DB 오류 등
                }
            }
        }
    }
}

@Composable
fun InputScreen(onDone: () -> Unit, editId: Long? = null, vm: InputViewModel = viewModel()) {
    LaunchedEffect(editId) { if (editId != null) vm.load(editId) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    val pickPhoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) vm.photoUri = uri.toString()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.editId == null) "식사 기록" else "기록 수정") },
                navigationIcon = { TextButton(onClick = onDone) { Text("취소") } },
                actions = { TextButton(onClick = { vm.save(onDone) }, enabled = vm.items.isNotEmpty() && !vm.saving) { Text("저장") } },
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 날짜·시간
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showDate = true }) {
                    Text(vm.dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd (E)", Locale.KOREAN)))
                }
                OutlinedButton(onClick = { showTime = true }) {
                    Text(vm.dateTime.format(DateTimeFormatter.ofPattern("HH:mm")))
                }
            }

            // 끼니
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MealType.entries.forEach { type ->
                    FilterChip(selected = vm.mealType == type, onClick = { vm.mealType = type }, label = { Text(type.label) })
                }
            }

            // 사진 (선택)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                vm.photoUri?.let { PhotoBox(it, 72.dp) }
                OutlinedButton(onClick = { pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) {
                    Text(if (vm.photoUri == null) "사진 선택 (선택 사항)" else "사진 바꾸기")
                }
                if (vm.photoUri != null) TextButton(onClick = { vm.photoUri = null }) { Text("사진 빼기") }
            }

            HorizontalDivider()

            // 음식 검색
            OutlinedTextField(
                value = vm.query,
                onValueChange = vm::onQueryChange,
                label = { Text("음식 검색") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("foodSearch"),
            )
            vm.results.forEach { food ->
                Text(
                    food.name,
                    Modifier.fillMaxWidth().clickable { vm.selectFood(food) }.padding(vertical = 8.dp).testTag("foodResult"),
                )
            }
            if (vm.query.isNotBlank() && vm.selectedFood == null && vm.results.isEmpty()) {
                Text("검색 결과가 없어요", color = MaterialTheme.colorScheme.outline)
            }

            OutlinedTextField(
                value = vm.amountText,
                onValueChange = { vm.amountText = it },
                label = { Text("섭취량 (g)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("amount"),
            )

            vm.preview?.let {
                Text("${it.summary()} · ${it.kcal.f1()}kcal", Modifier.testTag("nutrientPreview"))
            }
            Button(onClick = vm::addItem, enabled = vm.preview != null) { Text("음식 담기") }
            if (vm.source.isNotEmpty()) {
                Text(
                    "영양 데이터 출처: ${vm.source}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.testTag("dataSource"),
                )
            }

            // 담은 음식
            if (vm.items.isNotEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        vm.items.forEachIndexed { i, item ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("${item.foodName} ${item.amountG.f1()}g · ${item.nutrients.kcal.f1()}kcal", Modifier.weight(1f))
                                TextButton(onClick = { editingIndex = i }) { Text("양 수정") }
                                TextButton(onClick = { vm.items.removeAt(i) }) { Text("빼기") }
                            }
                        }
                        HorizontalDivider()
                        Text("합계 ${vm.total.kcal.f1()}kcal", style = MaterialTheme.typography.titleMedium)
                        Text(vm.total.summary(), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }

    editingIndex?.let { i ->
        val item = vm.items.getOrNull(i) ?: return@let
        var text by remember(i) { mutableStateOf(item.amountG.f1()) }
        val newAmount = text.toDoubleOrNull()?.takeIf { it > 0 }
        AlertDialog(
            onDismissRequest = { editingIndex = null },
            title = { Text("${item.foodName} 섭취량") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("섭취량 (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                TextButton(enabled = newAmount != null, onClick = {
                    vm.updateAmount(i, newAmount!!)
                    editingIndex = null
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { editingIndex = null }) { Text("취소") } },
        )
    }

    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = vm.dateTime.toLocalDate().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    // DatePicker는 UTC 자정 기준 millis를 돌려준다
                    state.selectedDateMillis?.let {
                        vm.dateTime = vm.dateTime.with(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDate = false
                }) { Text("확인") }
            },
        ) { DatePicker(state) }
    }

    if (showTime) {
        val state = rememberTimePickerState(vm.dateTime.hour, vm.dateTime.minute)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    vm.dateTime = vm.dateTime.withHour(state.hour).withMinute(state.minute)
                    showTime = false
                }) { Text("확인") }
            },
            text = { TimePicker(state) },
        )
    }
}
