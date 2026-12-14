# AI 사용 로그 — A

프롬프트는 입력한 그대로 붙여넣고, 결과와 내가 고친 부분만 짧게 덧붙인다.

- 담당: 황의석 (2022112164)
- 사용한 AI: Claude Code (터미널에서 코드를 읽고 수정·빌드·테스트까지 실행)
- 담당 범위: 함수 명세와 인터페이스 설계, 음식 DB 구성(`foods.json`), 영양소 계산·기간·분석 로직과 단위 테스트, Room DB와 사진 저장(`domain/`, `data/`), README
- 적는 방식: 프롬프트는 입력한 원문 그대로 옮겼다. 결과는 한두 줄로 요약했고, 수정에는 내가 직접 고치거나 확인·결정한 부분을 적었다 (없으면 "없음").
- 뺀 것: 이 로그 파일에 프롬프트를 정리해 달라는 요청만 한 프롬프트

## 2026-11-19 foods.json과 JsonFoodRepository (브랜치 `feature/food-data`)
- 프롬프트:
  ```
  foods.json을 넣을 폴더 만들어줘
  ```
- 결과: `app/src/main/assets/` 폴더를 만듦
- 수정: 없음
- 프롬프트:
  ```
  깃 브랜치 하나 만들어줘
  ```
- 결과: `master`에서 `feature/food-data` 브랜치를 만들고 전환함
- 수정: 없음
- 프롬프트:
  ```
  이 프로젝트의 구조를 읽어줘. FoodRepository 인터페이스, FakeFoodRepository, AppContainer, NutrientCalculator를 보고, app/src/main/assets/foods.json을 읽어서 쓰는 진짜 FoodRepository를 어디에 어떻게 만들지 계획만 알려줘. 아직 코드는 쓰지 마.
  ```
- 결과: `data/asset/JsonFoodRepository` 신설, Application에서 Context 전달, org.json 사용을 추천하는 계획을 받음 (영어로 답함)
- 수정: 없음 (답이 영어로 와서 다음 프롬프트에서 한국어로 설명해 달라고 함)
- 프롬프트:
  ```
  설명은 앞으로 한국어로 해줘. 계획대로 Application 방식과 org.json으로 진행해줘. 그리고 androidTest의 InputScreenTest 등이 Fake의 음식 이름에 의존하는지 먼저 확인해서 알려줘.
  ```
- 결과: `InputScreenTest`가 Fake의 쌀밥 값(35g)에 의존함을 확인하고 Fake를 주입하도록 수정. `JsonFoodRepository`, `DietDiaryApp`, 단위 테스트 9개를 작성했으나 `libs.versions.toml` 문법 오류로 빌드 실패
- 수정: 빌드를 막던 `libs.versions.toml` 24~26번째 줄의 끊어진 줄을 직접 고침
- 프롬프트:
  ```
  libs.versions.toml 24~26번째 줄의 끊어진 줄 수정했어. 단위 테스트와 androidTest 컴파일을 다시 돌려서 결과를 알려줘.
  ```
- 결과: 컴파일은 성공, 테스트 워커는 `GradleWorkerMain`을 못 찾아 실패. Gradle 홈을 영문 경로로 바꿔 다시 돌리니 단위 테스트 10개 통과
- 수정: 없음
- 프롬프트:
  ```
  에뮬도 경로에 한글이 있어서 경로 다 바꿨었는데 그럼 gradle도  그래야 해?
  ```
- 결과: `GRADLE_USER_HOME`은 별도 설정이고 아직 지정되지 않아 바꿔야 한다는 답과 방법을 받음
- 수정: 없음
- 프롬프트:
  ```
  너가 해줄 수 있어?
  ```
- 결과: 사용자 환경 변수 `GRADLE_USER_HOME`을 `C:\Android\.gradle`로 설정. 단위 테스트 10개 통과, androidTest 컴파일 성공
- 수정: 없음 (Android Studio를 다시 켜서 빌드가 되는지 직접 확인함)
- 프롬프트:
  ```
  지워줘
  ```
- 결과: 테스트용 임시 Gradle 폴더를 삭제함 (긴 경로 때문에 다시 시도해서 성공)
- 수정: 없음
- 프롬프트:
  ```
  다시 켜서 빌드 성공했고 지워줘.
  ```
- 결과: 예전 경로를 쓰던 데몬을 멈추고 사용자 폴더의 예전 `.gradle`을 삭제함
- 수정: 없음
- 프롬프트:
  ```
  sourceText()가 검색을 한 번도 하기 전에 불러도 JSON의 source 값을 돌려주게 고쳐줘. 이 함수가 suspend가 아니라서 로딩 방식을 바꿔야 할 것 같아. 방법을 먼저 설명하고 고친 다음, 이 동작을 확인하는 단위 테스트도 추가해줘.
  ```
- 결과: 로딩을 `Mutex`에서 `by lazy`로 바꾸고 테스트 2개를 추가. 단위 테스트 12개 통과
- 수정: 없음
- 프롬프트:
  ```
  변경된 파일 목록을 먼저 보여줘. local.properties와 .idea 파일이 없으면 두 번으로 나눠서 커밋해줘. 첫 번째는 assets/foods.json과 JsonFoodRepository, DietDiaryApp, AppContainer, Manifest, build 설정이고, 두 번째는 단위 테스트(JsonFoodRepositoryTest)와 InputScreenTest 수정. 커밋 메시지는 한국어로 한 줄씩 써줘. 푸시는 내가 확인한 뒤에 할게.
  ```
- 결과: `.idea/deviceManager.xml`이 스테이징돼 있어 커밋하지 않고 처리 방법을 물음
- 수정: 없음
- 프롬프트:
  ```
  1번으로 진행해줘. .idea/deviceManager.xml은 스테이징에서만 빼고 두 번에 나눠서 커밋해줘.
  ```
- 결과: 첫 시도는 메시지 전달 오류로 실패, 다시 해서 `9dcdea6`, `d003e68` 두 커밋을 만듦
- 수정: 없음 (`.idea/deviceManager.xml`은 커밋하지 않기로 정함)

## 2026-11-22 Room DB와 RoomMealRepository (브랜치 `feature/room-db`)
- 프롬프트:
  ```
  docs/식단앱_함수명세서_v2.md와 domain/repository의 MealRepository, PhotoStore, domain/model/Models.kt를 읽고, Room으로 진짜 MealRepository를 만들 계획을 알려줘. 엔티티 구조(식사 1건과 음식 항목들), 날짜·시간 저장 방식, 필요한 라이브러리와 플러그인을 포함해줘. 지금 Kotlin 2.2.10, AGP 9.5.1 환경이라 Room과 KSP 버전 호환 문제가 없는지도 먼저 확인해줘. 아직 코드는 쓰지 마.
  ```
- 결과: Room 2.8.5와 KSP 2.3.14, 엔티티 2개, UTC로 간주한 epoch millis 저장을 추천하는 계획을 받음. 버전 호환은 실제 빌드로 확인하기로 함
- 수정: 없음
- 프롬프트:
  ```
  추천대로 진행해줘
  ```
- 결과: `data/local/` 5개 파일, `MealValidator`, `MealMappersTest` 8개를 추가하고 `AppContainer`를 Room으로 교체, `ListToDetailTest`와 명세서 주석 수정. 단위 테스트 20개 통과, androidTest 컴파일 성공
- 수정: 없음
- 프롬프트:
  ```
  에뮬레이터에서 기록 저장, 수정, 삭제, 앱을 껐다 켜도 유지되는 것까지 다 확인했어. 이제 connectedDebugAndroidTest를 돌려서 ListToDetailTest와 InputScreenTest가 통과하는지 확인해줘. 실패하면 로그를 보고 원인을 알려줘.
  ```
- 결과: 에뮬레이터(Android 16)에서 `ListToDetailTest`, `InputScreenTest`를 포함한 3개 모두 통과
- 수정: 없음 (에뮬레이터에서 기록 저장·수정·삭제와 앱 재실행 후 유지를 직접 확인함)
- 프롬프트:
  ```
  지금 브랜치가 feature/room-db인지 확인하고, 변경된 파일 목록을 보여줘. local.properties와 .idea 파일이 없으면 두 번으로 나눠서 한국어 커밋 메시지로 커밋해줘. 1차는 Room 의존성, data/local, MealValidator, AppContainer, 2차는 단위 테스트(MealMappersTest)와 ListToDetailTest 수정, 명세서 수정이야. 푸시는 내가 확인한 뒤에 할게.
  ```
- 결과: 추적되지 않는 `.idea/deviceManager.xml`을 제외하고 `f538af3`, `5d48632` 두 커밋을 만듦 (`FakeMealRepository.kt`도 1차에 포함)
- 수정: 없음
- 프롬프트:
  ```
  feature/room-db를 origin에 푸시해줘.
  ```
- 결과: `origin/feature/room-db`로 푸시함
- 수정: 없음
- 프롬프트:
  ```
  이 브랜치의 변경 내용으로 PR 제목과 설명 초안을 한국어로 써줘. Room DB와 RoomMealRepository, MealValidator, MealMappers 단위 테스트, ListToDetailTest 수정, 샘플 기록 제거를 포함하고, 에뮬레이터에서 저장, 수정, 삭제, 재실행 후 유지까지 확인했다고 적어줘. 남은 일로 "사진 저장(PhotoStore)은 다음 PR"을 적어줘.
  ```
- 결과: PR 제목과 설명 초안을 받음
- 수정: 초안을 바탕으로 GitHub에서 직접 PR을 만듦

## 2026-11-23 사진 저장 FilePhotoStore와 DB 초기화 설정 (브랜치 `feature/photo-store`)
- 프롬프트:
  ```
  다음은 진짜 PhotoStore야. 선택한 사진의 content URI를 ContentResolver로 읽어서 filesDir/photos 폴더에 UUID 이름으로 복사하고, 저장한 file URI 문자열을 돌려줘. delete는 그 파일을 지워줘. 실패하면 IOException을 던져줘. 그리고 AppContainer의 photoStore를 이걸로 바꿔줘. 테스트에서 쓰기 쉽게 Context 대신 필요한 것만 받도록 만들어줘.
  ```
- 결과: 저장 폴더와 주소를 여는 함수만 받는 `FilePhotoStore`를 만들어 `AppContainer`에 연결. 사진을 못 지워도 기록 작업은 성공하도록 `RoomMealRepository`도 수정. 기존 단위 테스트 20개 통과
- 수정: 없음
- 프롬프트:
  ```
  빌드가 되는지 확인하고 단위 테스트를 전부 실행해줘. 새로 만든 PhotoStore에 맞는 단위 테스트가 가능하면 추가해줘.
  ```
- 결과: 빌드 성공. `FilePhotoStoreTest` 12개를 추가해 단위 테스트 32개 모두 통과
- 수정: 없음
- 프롬프트:
  ```
  팀원이 AppDatabase에 마이그레이션이 없어서 컬럼을 바꾸면 이미 설치된 앱이 꺼진다고 했어. 개발 중에는 DB를 새로 만들도록 fallbackToDestructiveMigration을 적용해줘. 지금 Room 2.8.5에서 쓰는 올바른 방식으로 하고, 동작과 주의점을 설명해줘.
  ```
- 결과: 디버그 빌드에서만 `fallbackToDestructiveMigration(dropAllTables = true)`를 적용하고, 컬럼을 바꾸면 version도 올려야 한다는 설명을 받음. 빌드·단위 테스트 통과, 실제 DB 초기화는 기기에서 확인하지 않음
- 수정: 없음
- 프롬프트:
  ```
  지금 브랜치가 feature/photo-store인지 확인하고, 변경된 파일 목록을 보여줘. local.properties와 .idea 파일이 없으면 두 번으로 나눠서 한국어 커밋 메시지로 커밋해줘. 1차는 FilePhotoStore, AppContainer(photoStore 연결), RoomMealRepository, 2차는 FilePhotoStoreTest와 Room 디버그 DB 초기화 설정(fallbackToDestructiveMigration)이야. 푸시는 내가 확인한 뒤에 할게.
  ```
- 결과: 추적되지 않는 `.idea/deviceManager.xml`과 `docs/ai-log-A.md`를 빼고 `31025c2`, `7a4f37e` 두 커밋을 만듦 (`AppContainer.kt`는 내용을 나눠 담음)
- 수정: 없음

- 프롬프트:
  ```
  docs/ai-log-A.md 커밋하고 feature/photo-store 푸시해줘
  ```
- 결과: `docs/ai-log-A.md`를 `dfd54b9`로 커밋하고 `feature/photo-store`를 origin에 푸시함
- 수정: 없음
- 프롬프트:
  ```
  애뮬레이터에서 확인했어 pr 만들자
  ```
- 결과: `gh`가 설치되어 있지 않아 PR을 직접 만들지 못하고, PR 만드는 링크와 제목·설명 초안을 받음
- 수정: 없음 (에뮬레이터에서 직접 확인한 뒤 GitHub에서 PR을 만듦)

## 2026-11-27 핵심 순수 함수 단위 테스트 (브랜치 `feature/core-tests`)
- 프롬프트:
  ```
  NutrientCalculator 단위 테스트를 test/ 아래에 써줘. 100g, 150g, 0g, 음수 입력(예외), 여러 항목 합산을 확인하고, kcal는 탄수화물×4 + 단백질×4 + 지방×9로 검증해줘.
  ```
- 결과: `NutrientCalculatorTest` 11개를 추가함 (명세서 테스트 1~8번 포함). 단위 테스트 43개 모두 통과
- 수정: 없음
- 프롬프트:
  ```
  PeriodRanges 테스트를 써줘. now를 고정해서 최근 30일(오늘−29일 0시~now), 이번 주(이번 월요일 0시~now), 지난주(지난 월요일 0시~일요일 23:59:59.999999999)를 검증해줘.
  ```
- 결과: 기준 시각을 2026-12-15(화) 12:00으로 고정한 `PeriodRangesTest` 12개를 추가함 (자정, 해 넘김, 윤년 경계 포함). 단위 테스트 55개 모두 통과
- 수정: 없음
- 프롬프트:
  ```
  MealAnalyzer 테스트를 써줘. 하루 합계와 끼니 수, 최근 30일 합계와 하루 평균(기록이 있는 날 기준), 끼니 유형별 평균을 확인하고 기록이 없는 경우도 넣어줘.
  ```
- 결과: `MealAnalyzerTest` 19개를 추가함. 처음에는 기준 시각 뒤의 기록을 넣은 테스트 실수로 2개가 실패해 날짜를 고친 뒤 단위 테스트 74개 모두 통과
- 수정: 없음
- 프롬프트:
  ```
  지금 브랜치가 feature/core-tests인지 확인하고, 변경된 파일 목록을 보여줘. local.properties와 .idea 파일이 없으면 NutrientCalculator, PeriodRanges, MealAnalyzer 테스트를 각각 한국어 커밋 메시지로 나눠서 커밋해줘. docs/ai-log-A.md가 바뀌어 있으면 따로 커밋해줘. 푸시는 내가 확인한 뒤에 할게.
  ```
- 결과: 추적되지 않는 `.idea/deviceManager.xml`을 빼고 `b023e06`, `3f61032`, `50f70f3` 세 커밋을 만듦. `docs/ai-log-A.md`는 바뀐 것이 없어 커밋하지 않음
- 수정: 없음
- 프롬프트:
  ```
  feature/core-tests 푸시해줘
  ```
- 결과: `feature/core-tests`를 origin에 푸시함
- 수정: 없음
- 프롬프트:
  ```
  초안 써줘
  ```
- 결과: 테스트 3종과 명세서 24개 항목 반영을 정리한 PR 제목과 설명 초안을 받음
- 수정: 초안을 바탕으로 GitHub에서 직접 PR을 만듦

## 2026-12-05 AI 로그 브랜치와 README 초안 (브랜치 `feature/ai-log-a`, `feature/readme`)
- 프롬프트:
  ```
  지금 master의 변경(docs/ai-log-A.md)을 그대로 가지고 feature/ai-log-a 브랜치를 새로 만들어서 이동해줘. 그다음 docs/ai-log-A.md만 한국어 커밋 메시지로 커밋해줘. 푸시는 내가 할게.
  ```
- 결과: 변경을 가진 채 `feature/ai-log-a` 브랜치를 만들어 이동하고 `docs/ai-log-A.md`만 `5d03cec`로 커밋함
- 수정: 없음
- 프롬프트:
  ```
  feature/ai-log-a 푸시해줘
  ```
- 결과: `feature/ai-log-a`를 origin에 푸시함
- 수정: 없음
- 프롬프트:
  ```
  이 프로젝트를 읽고 README.md 초안을 써줘. 앱 소개, 설치와 실행 방법(Android Studio, minSdk 26), 사용한 데이터(식품의약품안전처 통합식품영양성분정보, 음식 파일, 100g 기준, 106개, 출처 표시 위치), 기능 목록, 테스트 실행 방법과 테스트 개수를 포함해줘. 역할 분담과 AI 프롬프트 목록은 빈 칸으로 남겨줘.
  ```
- 결과: 최신 master 기준으로 README 초안을 작성함. 단위 테스트 74개는 master에서 실제로 실행해 확인하고, UI 테스트 8개는 코드의 테스트 수를 셈
- 수정: 없음

## 2026-12-06 README 커밋과 PR (브랜치 `feature/readme`)
- 프롬프트:
  ```
  지금 브랜치가 feature/readme인지 확인하고, README.md만 한국어 커밋 메시지로 커밋해줘. .idea와 local.properties는 제외하고 푸시는 내가 할게.
  ```
- 결과: 최신 master에서 만든 `feature/readme`임을 확인하고 `README.md`만 `14cc84f`로 커밋함
- 수정: 없음
- 프롬프트:
  ```
  feature/readme 푸시해줘
  ```
- 결과: `feature/readme`를 origin에 푸시함
- 수정: 없음
- 프롬프트:
  ```
  PR 제목과 설명 초안 써줘
  ```
- 결과: README PR의 제목과 설명 초안을 받음 (채워야 할 빈칸과 확인하지 않은 UI 테스트 실행 포함)
- 수정: 초안을 바탕으로 GitHub에서 직접 PR을 만듦

## 2026-12-11 AI 로그 반영 확인과 README 마무리 (브랜치 `feature/ai-log-a`, `master`, `feature/readme-final`)
- 프롬프트:
  ```
  ai로그가  최신화 되어있는지 확인해줘
  ```
- 결과: 이번 세션 프롬프트가 모두 들어 있고, 마지막에 추가한 40줄만 아직 커밋 전임을 확인함
- 수정: 없음
- 프롬프트:
  ```
  docs/ai-log-A.md 커밋해줘
  ```
- 결과: `feature/ai-log-a`에 `docs/ai-log-A.md`만 `58e19e0`로 커밋함
- 수정: 없음
- 프롬프트:
  ```
  feature/ai-log-a 푸시해줘
  ```
- 결과: `feature/ai-log-a`를 origin에 푸시함
- 수정: 없음
- 프롬프트:
  ```
  README.md가 어느 브랜치에 커밋돼 있는지, 아니면 아직 커밋 전인지 알려줘.
  ```
- 결과: `feature/readme`의 `14cc84f`에 커밋돼 있고 PR #10으로 원격 master에 병합됐음을 확인함. 지금 브랜치에 README가 안 보이는 이유도 설명받음
- 수정: 없음
- 프롬프트:
  ```
  master로 이동해서 최신 상태로 받아줘
  ```
- 결과: `master`로 이동해 원격과 같은 `8c927df`까지 받음 (README.md 추가)
- 수정: 없음
- 프롬프트:
  ```
  feature/ai-log-a 지금 merge 됐는 지 확인해
  ```
- 결과: 원격 master에 PR #11(`463d957`)로 병합됐음을 확인함
- 수정: 없음
- 프롬프트:
  ```
  README.md를 마무리해줘. 브랜치는 feature/readme-final이고 master에서 만든 상태야.

  1. 사용한 데이터 표의 "범위" 칸을 선정 기준 설명으로 바꿔줘.
     (식약처 음식 100g 기준 데이터에서 같은 이름 변형들의 중앙값으로 106개 선정,
     우유·과일·콜라·아메리카노는 음식 파일에 없어서 제외)
  2. 역할 분담 표를 채워줘.
     - A(0904hus): 함수 명세와 인터페이스 설계, 음식 DB 구성, 영양소 계산·기간·분석 로직과 단위 테스트, Room DB와 사진 저장, README
     - B(jooongheon): 목록·입력·상세·분석 화면, 디자인과 접근성, Compose UI 테스트
  3. "AI 사용 기록" 섹션의 직접 작성 자리표시자를 지우고 docs/ai-log-A.md, docs/ai-log-B.md 링크로 바꿔줘.
     각자 사용한 프롬프트 원문 목록이라는 설명을 한 줄 붙여줘.
  4. "시연 영상" 섹션을 추가하고 YouTube 링크 자리(추후 입력)를 만들어줘.

  .idea와 local.properties는 건드리지 마. 수정 후 diff만 보여주고, 커밋은 내가 확인한 뒤에 할게.
  ```
- 결과: README의 데이터 범위 칸에 선정 기준을 쓰고, 역할 분담 표, AI 로그 링크, 시연 영상 자리를 추가한 뒤 diff를 보여 줌
- 수정: 없음
- 프롬프트:
  ```
  README.md 한국어 커밋 메시지로 커밋해줘
  ```
- 결과: `feature/readme-final`에 README.md만 `1160e6d`로 커밋함
- 수정: 없음
- 프롬프트:
  ```
  feature/readme-final 푸시해줘
  ```
- 결과: `feature/readme-final`을 origin에 새 브랜치로 푸시함
- 수정: 없음
- 프롬프트:
  ```
  PR 제목과 설명 초안 써줘
  ```
- 결과: README 마무리 PR의 제목과 설명 초안을 받음
- 수정: 초안을 바탕으로 GitHub에서 직접 PR을 만듦
