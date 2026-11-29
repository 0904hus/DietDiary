package com.example.dietdiary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.LineBreak

/**
 * 한국어가 "기록
한 날"처럼 단어 중간에서 끊기지 않게 어절(띄어쓰기) 단위로 줄을 바꾼다.
 * (Android 13 이상에서 동작하고, 그 아래 버전은 기존처럼 글자 단위로 바뀐다.)
 */
private val phraseBreak = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase)

// 어절 줄바꿈 규칙은 한국어 글에만 적용되므로, 기기 언어가 영어여도 글자를 한국어로 다루게 한다
private fun TextStyle.k() = copy(lineBreak = phraseBreak, localeList = LocaleList("ko-KR"))

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.k(), displayMedium = base.displayMedium.k(), displaySmall = base.displaySmall.k(),
    headlineLarge = base.headlineLarge.k(), headlineMedium = base.headlineMedium.k(), headlineSmall = base.headlineSmall.k(),
    titleLarge = base.titleLarge.k(), titleMedium = base.titleMedium.k(), titleSmall = base.titleSmall.k(),
    bodyLarge = base.bodyLarge.k(), bodyMedium = base.bodyMedium.k(), bodySmall = base.bodySmall.k(),
    labelLarge = base.labelLarge.k(), labelMedium = base.labelMedium.k(), labelSmall = base.labelSmall.k(),
)
