package com.example.dietdiary.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.dietdiary.domain.model.MealType
import com.example.dietdiary.domain.model.Nutrients

// 화면 꾸밈에 쓰는 공통 요소: 영양소·끼니 색, 히어로 카드, 비율 막대, 도넛 차트

// 영양소 색: 탄수화물(노랑), 단백질(청록), 지방(분홍). 원색보다 살짝 채도를 낮춘 색. 색만으로 구분하지 않게 항상 이름과 같이 보여 준다.
val CarbColor = Color(0xFFEDAE4C)
val ProteinColor = Color(0xFF3FB3A3)
val FatColor = Color(0xFFEB8291)

val MealType.emoji: String
    get() = when (this) {
        MealType.BREAKFAST -> "🌅"
        MealType.LUNCH -> "☀️"
        MealType.DINNER -> "🌙"
        MealType.SNACK -> "🍪"
    }

/** 끼니마다 고유 색 (도넛 차트, 진행 막대, 사진 없는 칸 배경) */
val MealType.tint: Color
    get() = when (this) {
        MealType.BREAKFAST -> Color(0xFFEDAE4C)
        MealType.LUNCH -> Color(0xFFEE8D68)
        MealType.DINNER -> Color(0xFF8580E0)
        MealType.SNACK -> Color(0xFFE387BA)
    }

/** "530.0kcal"처럼 숫자는 굵게, 단위는 작게. 글자로는 이어진 하나라 화면 낭독기와 테스트가 그대로 읽는다. */
fun unitString(value: String, unit: String, unitColor: Color): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(value) }
    withStyle(SpanStyle(fontSize = 0.55.em, fontWeight = FontWeight.Medium, color = unitColor)) { append(unit) }
}

// 원색보다 살짝 차분한 파랑. 흰 글자 대비 4.5:1 이상인 색끼리만 섞는다
private val heroBrush = Brush.linearGradient(listOf(Color(0xFF2559BD), Color(0xFF2F6BD8)))
val OnHero = Color.White
val OnHeroSub = Color.White.copy(alpha = 0.85f)

/** 파란 그라데이션 위에 옅은 원 두 개를 깐 강조 카드 */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(heroBrush)
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.08f), radius = size.height * 0.85f, center = Offset(size.width, 0f))
                drawCircle(Color.White.copy(alpha = 0.06f), radius = size.height * 0.45f, center = Offset(size.width * 0.72f, size.height))
            }
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** 탄·단·지가 열량에서 차지하는 비율을 한 줄 막대로. 수치는 옆의 글자로 읽히므로 낭독기는 건너뛴다. */
@Composable
fun MacroBar(n: Nutrients, modifier: Modifier = Modifier, height: Dp = 8.dp, track: Color = MaterialTheme.colorScheme.surfaceVariant) {
    val parts = listOf(n.carbs * 4 to CarbColor, n.protein * 4 to ProteinColor, n.fat * 9 to FatColor).filter { it.first > 0 }
    Row(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(2.dp)).background(track).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        parts.forEach { (v, c) -> Box(Modifier.weight(v.toFloat()).fillMaxHeight().background(c)) }
    }
}

/** 색 점 + 영양소 이름 + g. 세 칸으로 나눠 좁은 화면에서도 줄이 넘치지 않게 한다. */
@Composable
fun MacroLegend(n: Nutrients, textColor: Color = MaterialTheme.colorScheme.onSurface, subColor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(Modifier.fillMaxWidth()) {
        listOf(Triple("탄수화물", n.carbs, CarbColor), Triple("단백질", n.protein, ProteinColor), Triple("지방", n.fat, FatColor)).forEach { (name, g, c) ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(c))
                    Text(name, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelMedium, color = subColor)
                }
                Text("${g.f1()}g", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = textColor)
            }
        }
    }
}

/** 끼니 이모지를 끼니 색 바탕에 얹은 작은 칸 */
@Composable
fun MealBadge(type: MealType, size: Dp, background: Color = type.tint.copy(alpha = 0.16f)) {
    Box(Modifier.size(size).clip(MaterialTheme.shapes.small).background(background).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Text(type.emoji, style = if (size >= 48.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium)
    }
}

/** 비율 도넛 차트. 조각 사이에 작은 틈을 둔다. 수치는 옆 범례 글자로 읽힌다. */
@Composable
fun Donut(slices: List<Pair<Float, Color>>, modifier: Modifier = Modifier, track: Color = MaterialTheme.colorScheme.surfaceVariant) {
    Canvas(modifier.clearAndSetSemantics {}) {
        val stroke = size.minDimension * 0.17f
        val topLeft = Offset(stroke / 2, stroke / 2)
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
        val shown = slices.filter { it.first > 0 }
        val total = shown.sumOf { it.first.toDouble() }.toFloat()
        val gap = if (shown.size > 1) 3f else 0f
        var start = -90f
        shown.forEach { (v, c) ->
            val sweep = 360f * v / total
            drawArc(c, start + gap / 2, (sweep - gap).coerceAtLeast(0.5f), false, topLeft, arcSize, style = Stroke(stroke))
            start += sweep
        }
    }
}
