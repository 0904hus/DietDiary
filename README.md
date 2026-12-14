# 식단 일기 (DietDiary)

끼니마다 먹은 음식과 양을 기록하면 탄수화물·단백질·지방과 열량을 계산해 보여 주는 안드로이드 앱입니다.
한 끼를 기록 1건으로 저장하고(예: 아침 = 밥, 국, 반찬), 날짜별 목록과 주간·최근 30일 분석으로 식습관을 돌아볼 수 있습니다.

- 음식은 앱에 내장된 식품의약품안전처 데이터에서 검색해 고릅니다. 이름과 영양소를 직접 입력하는 기능은 없습니다.
- 모든 기록은 기기 안(Room DB)에만 저장되고, 사진은 앱 전용 저장소에 복사해 둡니다. 네트워크를 쓰지 않습니다.

## 설치와 실행

### 필요한 것
- Android Studio (AGP 9.5.1을 지원하는 버전). JDK는 Android Studio에 포함된 것을 쓰면 됩니다.
- Android 8.0 (API 26) 이상 기기 또는 에뮬레이터 — `minSdk 26`, `targetSdk 37`

### 실행 방법
1. 저장소를 내려받습니다.
   ```bash
   git clone https://github.com/0904hus/DietDiary.git
   ```
2. Android Studio에서 **File → Open**으로 `DietDiary` 폴더를 엽니다. Gradle Sync가 끝날 때까지 기다립니다.
3. 상단에서 기기(에뮬레이터)를 고르고 **Run 'app'**(▶)을 누릅니다.

명령줄로 설치하려면 기기를 연결한 뒤 아래를 실행합니다.
```bash
./gradlew installDebug        # Windows: gradlew.bat installDebug
```

> **Windows 주의:** 프로젝트 경로나 사용자 폴더 경로에 한글이 있으면 빌드나 테스트가 실패할 수 있습니다.
> 프로젝트는 `C:\dev\DietDiary`처럼 영문 경로에 두고, 필요하면 환경 변수 `GRADLE_USER_HOME`을 영문 경로(예: `C:\Android\.gradle`)로 지정하세요.

## 사용한 데이터

| 항목 | 내용 |
|---|---|
| 출처 | 식품의약품안전처 통합식품영양성분정보 (공공데이터포털) |
| 범위 | 식약처 음식 데이터(100g 기준)에서 이름이 같은 변형들의 영양소 **중앙값**으로 음식 **106개**를 선정. 우유·과일·콜라·아메리카노는 음식 파일에 없어서 제외 |
| 기준 | **100g당** 탄수화물·단백질·지방(g) |
| 위치 | `app/src/main/assets/foods.json` |
| 출처 표시 | 앱의 **식사 기록 화면**("음식 담기" 아래)과 **식사 분석 화면**(맨 아래)에 "영양 데이터 출처: …"로 표시 |

`foods.json` 형식:
```json
{
  "source": "식품의약품안전처 통합식품영양성분정보 (공공데이터포털, 음식, 100g 기준)",
  "foods": [
    { "id": 1, "name": "쌀밥", "carbs": 37.33, "protein": 3.36, "fat": 0.32 }
  ]
}
```

### 계산 방식
- 영양소 = 100g당 값 × 섭취량(g) ÷ 100
- 열량(kcal) = 탄수화물 × 4 + 단백질 × 4 + 지방 × 9
  - 식약처 데이터에 표기된 열량이 아니라 위 식으로 계산하므로, 표기 열량과 조금 다를 수 있습니다.
- 기록의 영양소는 **저장할 때의 값**으로 남습니다. 음식 데이터가 바뀌어도 과거 기록은 변하지 않습니다.
- 분석의 하루 평균은 **기록이 있는 날 수**로 나눕니다. 기록이 없는 날은 평균에서 뺍니다.

## 기능

### 식사 목록 (첫 화면)
- 날짜별로 묶어 하루 총열량과 끼니 수를 보여 줍니다 (최신 날짜부터).
- 끼니마다 끼니 종류, 시각, 음식, 열량, 사진 썸네일을 카드로 보여 줍니다.
- 카드를 누르면 상세 화면, 오른쪽 위 **분석**을 누르면 분석 화면으로 이동합니다.

### 식사 기록 · 수정
- 날짜와 시간, 끼니(조식·중식·석식·간식/음료)를 고릅니다.
- 갤러리에서 사진을 고를 수 있습니다 (선택 사항). 사진은 앱 안에 복사해 저장합니다.
- 음식을 이름으로 검색해 고르고 섭취량(g)을 넣으면 영양소와 열량을 미리 보여 줍니다.
- 한 끼에 음식을 여러 개 담고, 담은 음식의 양을 고치거나 뺄 수 있습니다. 합계도 함께 보여 줍니다.
- 음식이 없거나 저장에 실패하면 안내 문구를 띄웁니다. 저장 버튼을 연달아 눌러도 기록은 하나만 생깁니다.

### 식사 상세
- 끼니, 날짜·시간, 사진, 총열량과 영양소, 음식별 섭취량과 영양소를 보여 줍니다.
- **수정**으로 기록을 고치고, **삭제**로 확인 창을 거쳐 기록과 사진을 함께 지웁니다.

### 식사 분석
- **주간**(이번 주부터 이전 주로 이동)과 **최근 30일**(오늘 포함 30일)을 전환해 봅니다. 한 주는 월요일에 시작합니다.
- 기간의 총열량, 하루 평균 열량, 기록한 날 수를 보여 줍니다.
- 끼니별 탄수화물·단백질·지방의 합계와 하루 평균, 끼니별 열량 비율을 보여 줍니다.

## 테스트

### 로컬 단위 테스트 — 74개
DB, 사진, 안드로이드 기기 없이 JVM에서 실행합니다.
```bash
./gradlew testDebugUnitTest   # Windows: gradlew.bat testDebugUnitTest
```

| 테스트 파일 | 개수 | 대상 |
|---|---|---|
| `NutrientCalculatorTest` | 11 | 섭취량별 영양소 계산, 0g, 음수 예외, 합산, 열량 계산식 |
| `PeriodRangesTest` | 12 | 최근 30일, 이번 주, 지난주의 시작·끝 경계 |
| `MealAnalyzerTest` | 19 | 하루 합계와 끼니 수, 기간 합계와 하루 평균, 끼니별 합계와 평균, 기록 없음 |
| `MealMappersTest` | 8 | DB 저장 형식 변환(날짜·시간, 음식 순서), 입력 검증 |
| `JsonFoodRepositoryTest` | 11 | `foods.json` 읽기, 음식 검색, 데이터 출처 문구 |
| `FilePhotoStoreTest` | 12 | 사진 복사·삭제, 실패 시 처리 |
| `ExampleUnitTest` | 1 | 기본 예제 |

### Compose UI 테스트 — 8개
에뮬레이터나 기기를 연결한 뒤 실행합니다.
```bash
./gradlew connectedDebugAndroidTest   # Windows: gradlew.bat connectedDebugAndroidTest
```

| 테스트 파일 | 개수 | 확인하는 것 |
|---|---|---|
| `InputScreenTest` | 1 | 음식과 섭취량을 넣으면 영양소 미리보기가 보인다 |
| `InputSaveErrorTest` | 3 | 음식 없이 저장하면 안내, 연달아 저장해도 기록 1건, 지워진 기록 수정 시 안내 |
| `ListToDetailTest` | 1 | 목록 항목을 누르면 상세 화면으로 이동한다 |
| `AnalysisScreenTest` | 2 | 최근 30일로 바꾸면 결과가 바뀐다, 기록 없는 주 안내와 다음 주 이동 제한 |
| `ExampleInstrumentedTest` | 1 | 기본 예제 |

## 프로젝트 구조

```
app/src/main/java/com/example/dietdiary/
├─ ui/                 화면 (list, input, detail, analysis, theme)
├─ domain/
│  ├─ model/           데이터 모델 (MealEntry, MealItem, Nutrients, Food …)
│  ├─ repository/      인터페이스 (FoodRepository, MealRepository, PhotoStore)
│  └─ logic/           순수 함수 (NutrientCalculator, PeriodRanges, MealAnalyzer, MealValidator)
├─ data/
│  ├─ asset/           foods.json을 읽는 JsonFoodRepository
│  ├─ local/           Room DB와 RoomMealRepository
│  ├─ photo/           사진을 앱 저장소에 복사하는 FilePhotoStore
│  └─ fake/            개발·테스트용 가짜 구현
└─ AppContainer.kt     앱 전체에서 쓰는 저장소를 만들어 연결
```

- 사용 기술: Kotlin, Jetpack Compose (Material 3), Navigation Compose, Room 2.8.5 (KSP), Coroutines·Flow
- 함수별 입력·출력과 규칙은 [`docs/식단앱_함수명세서_v2.md`](docs/식단앱_함수명세서_v2.md)에 있습니다.

## 역할 분담

| 이름 | 담당 |
|---|---|
| A (0904hus) | 함수 명세와 인터페이스 설계, 음식 DB 구성, 영양소 계산·기간·분석 로직과 단위 테스트, Room DB와 사진 저장, README |
| B (jooongheon) | 목록·입력·상세·분석 화면, 디자인과 접근성, Compose UI 테스트 |

## AI 사용 기록 (프롬프트 목록)

각자 AI에게 입력한 프롬프트 원문 목록입니다.

- A: [`docs/ai-log-A.md`](docs/ai-log-A.md)
- B: [`docs/ai-log-B.md`](docs/ai-log-B.md)

## 시연 영상

- YouTube: https://youtu.be/qWcMJiTn5Bc

