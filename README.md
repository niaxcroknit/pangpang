# 팡팡파라팡 (PangPang) — 안드로이드 프로젝트

- 웹에서 바로 해보기: https://niaxcroknit.github.io/pangpang/
- 개인정보처리방침: https://niaxcroknit.github.io/pangpang/privacy.html

게임은 `app/src/main/assets/` 폴더에 있어요.
- `index.html`: 게임 규칙·레벨·화면 구성
- `redesign.css`: 화면 디자인
- `logo.webp`, `mascots.webp`: 로고와 블록 친구 그림

## APK 만들기
1. Android Studio 설치 후 **Open** → 이 `PangPang` 폴더 선택 (GitHub에서 받을 때는 **File › New › Project from Version Control** 에 `https://github.com/niaxcroknit/pangpang` 입력)
2. Gradle 동기화가 끝날 때까지 기다리기 (처음엔 몇 분 걸림)
3. 휴대폰 USB 연결(개발자 옵션 → USB 디버깅 켜기) → ▶ Run
4. 설치 파일만 필요하면: Build → Build App Bundle(s) / APK(s) → Build APK(s)

## 레벨 바꾸는 곳
`index.html` 안의 `levelCfg(n)` 함수 — 난이도 구간(10·30·60·100단계, 그 뒤 100단계마다)별로 숫자 범위, 목표, 터뜨릴 횟수, 최소 연결 수가 정해져 있어요. 구간이 바뀔 때 뜨는 안내 문구는 `TIER_NOTE`에 있어요.

## 글꼴
본문·숫자는 나눔스퀘어 네오, 제목과 캐릭터는 그림 파일(`logo.webp`, `mascots.webp`)이에요. 화면에 쓰인 글자만 골라서 `index.html` 안에 넣어 뒀기 때문에 인터넷이 없어도 글꼴이 그대로 나와요. 화면 문구를 새로 추가하면 그 글자는 기본 글꼴로 보일 수 있으니, 글꼴을 다시 만들어 넣어야 해요. (나눔 글꼴 라이선스: 상업적 무료)

## 앱에서 따로 처리하는 것 (MainActivity.java)
- **뒤로가기**: 창이 떠 있으면 창을 닫고, 게임 중이면 첫 화면으로 가요. 첫 화면에서만 앱이 닫혀요.
- **하던 판 저장**: 앱을 잠깐 나가면(전화, 홈 버튼) 하던 판을 저장하고, 다시 들어와 같은 모드를 누르면 이어서 해요.
- **다크 모드**: 폰 설정을 따라가요. 게임 안에서 밝기 버튼으로 직접 고르면 그 설정이 우선이에요. 상태바 색도 같이 바뀌어요.

## 출시용 파일 만들기 (플레이스토어용 .aab)
1. Android Studio 메뉴 **Build › Generate Signed App Bundle / APK** → **Android App Bundle** 선택
2. **Create new...** 로 서명 키(.jks)를 새로 만들어요. 비밀번호와 별칭(alias)을 정해서 입력해요.
3. **release** 를 고르고 Finish → `app/release/app-release.aab` 가 생겨요. 이 파일을 Play Console에 올려요.
4. **서명 키 파일과 비밀번호는 꼭 따로 백업해 두세요.** 잃어버리면 업데이트를 올릴 수 없어요. (Play 앱 서명을 켜 두면 Google이 배포용 키를 대신 보관해 줘요.)
5. 업데이트할 때마다 `app/build.gradle` 의 `versionCode` 를 1씩 올리고, `versionName` 도 바꿔요(예: 1.0 → 1.1).

스토어 설명, 아이콘·그래픽·스크린샷, 개인정보처리방침은 `play-store` 폴더에 있어요. 개인정보처리방침 공개 링크: https://niaxcroknit.github.io/pangpang/privacy.html

## 설정과 점수
- 첫 화면 오른쪽 위 톱니바퀴: 소리, 진동, 어두운 화면, 큰 글씨, 누르기로 잇기
- 첫 화면 아래 칭호·점수 버튼: 점수 가게(블록 친구 꾸미기, 힌트·섞기, 테마 미리 열기). 가격은 `index.html`의 `ACC`, `TOOL_PRICE`, `THEME_PRICE`, 칭호는 `TITLES`
- 틀리게 이으면 기회가 1 줄어요(`miss` 함수). 단계별 기회 수는 `levelCfg` 안의 `c.moves`
- 숫자 잠금(200단계부터, 300단계부터 이중 잠금): `levelCfg`의 `lockP`(잠금 확률), `lock2`(이중 잠금 비율). 풀리는 규칙은 `unlockAround`
- 블록이 떨어진 뒤 답이 없으면 새 블록 숫자를 다시 골라요(`refillSmart`). 그래도 막히면 "판 섞기" 창이 떠요(`checkDead`)
- 태블릿(가장 짧은 변 600dp 이상)은 가로·세로 모두 돼요. 휴대폰은 세로 고정이에요(`MainActivity`의 `setRequestedOrientation`). 화면 배치는 `redesign.css` 맨 아래 "tablets & landscape" 부분

## Android 16(API 36) 대응
- `compileSdk`/`targetSdk` 36, Android Gradle Plugin 8.11.1. 처음 열 때 Android Studio가 Gradle이나 플러그인 업그레이드를 권하면 **업그레이드해도 괜찮아요.**
- 뒤로가기: Android 13 이상은 새 방식(`OnBackInvokedCallback`), 그 아래는 예전 방식으로 처리해요.
- Android 15 이상은 화면이 상태바 밑까지 깔려서, 시스템 바 높이만큼 여백을 줘요.
- 게임 파일은 `https://appassets.androidplatform.net/assets/`라는 앱 안 주소로 열어요(게임 파일은 앱 안에 있어요. 인터넷은 랭킹에만 써요). 결과 그림 만들기와 복사 기능 때문에 필요해요.

## 자랑하기 · 기록 옮기기 · 의견
- 첫 화면 트로피 버튼: 무한 모드 랭킹(이번 주 · 전체)
- 결과 화면의 **카톡으로 자랑하기**: 결과 카드 그림을 만들어 카카오톡으로 바로 보내요. 카톡이 없으면 공유 목록이 떠요(`ShareProvider.java`, `MainActivity`의 `shareImage`).
- 설정 › **기록 옮기기**: 기록 전체를 `PANG1.`로 시작하는 코드로 복사하고, 새 폰에서 붙여 넣어 불러와요.
- 설정 › **의견 보내기**: 메일 앱을 열어 kimseohappiness@gmail.com 으로 보내요(`MainActivity`의 `sendMail`).
- 무한 모드는 오래 할수록 돌려받는 기회가 줄어서 언젠가 끝나요(`endlessBonus`).

## 무한 모드 랭킹 (Supabase)
- 서버: Supabase 프로젝트 `ppojjak` 안의 `pangpang_runs` 표와 함수 `pangpang_submit`, `pangpang_board`, `pangpang_rename` (팡팡파라팡 전용, 다른 표와 섞이지 않아요)
- 앱은 `index.html`의 `RANK_URL`, `RANK_KEY`(공개용 publishable 키)로 함수만 불러요. 표는 직접 읽거나 쓸 수 없게 잠겨 있어요.
- 랭킹 이름을 정한 사람만 무한 모드가 끝날 때 점수가 올라가요. 인터넷이 없으면 가장 높은 기록을 기억해 뒀다가 다음에 올려요.
- 말이 안 되는 점수(터뜨린 횟수에 비해 너무 높거나 너무 빠른 기록)와 10초 안에 연달아 올리는 것은 서버에서 거절해요. 금지어는 `banned_words` 표를 같이 써요.
- 기록 지우기(요청이 오면): Supabase SQL 편집기에서 `delete from public.pangpang_runs where nick = '이름';`

## 진행 기록 자동 저장 (Supabase)
- 단계를 하나 깨면 기기마다 12자리 기록 코드(`save.cloud`)가 생기고, 저장할 때마다 몇 초 뒤 `pangpang_saves` 표에 올라가요(`pangpang_cloud_put` / `pangpang_cloud_get`).
- 설정 › 기록 자동 저장: 내 코드 보기·복사, 다른 기기 코드 넣어서 불러오기. 새 기기 첫 화면 아래에도 "다른 기기 기록 불러오기"가 떠요.
- 두 기록을 합칠 때는 더 많이 간 쪽으로 맞춰요(`mergeSave`: 단계·별·최고 기록은 큰 값, 쓸 수 있는 점수는 더 많이 한 쪽 기록).
- 소리·진동·밝기 같은 설정과 하던 판은 기기에만 남아요.
- 기록 지우기(요청이 오면): `delete from public.pangpang_saves where code = 'ABCDEFGH2345';`

## 1.3에서 추가된 것
- **오늘의 퍼즐 랭킹**: `pangpang_daily` 표, 함수 `pangpang_daily_submit` / `pangpang_daily_board` (하루에 기기당 가장 좋은 기록 하나, 점수 높은 순 · 같으면 빠른 순)
- **랭킹 화면**: 오늘의 퍼즐 / 무한 · 이번 주 / 무한 · 전체 탭 (`showRanking`)
- **이번 주 미션**: `MISSIONS` 중 3개를 주마다 골라요(`weekMissions`). 하나에 1,500점, 셋 다 받으면 힌트 2 + 섞기 1. 진행은 `mission(ev)`로 늘려요
- **배지**: `BADGES` 16개. 조건은 각 배지의 `ok`. 새로 받으면 첫 화면 메달 버튼에 점이 떠요
- **겨울 이벤트**: 12월에만 눈이 내리고(`html.winter`), 겨울 테마는 12월에 오늘의 퍼즐을 깨면 계속 가져요. 털모자(`ACC.knit`)는 12월에만 가게에 나와요. 주소 끝에 `?winter=1`을 붙이면 미리 볼 수 있어요
- **아침 알림**: `Reminder.java`(매일 8:30쯤 예약), `ReminderReceiver.java`(알림 띄우기, 재부팅 후 다시 예약). 오늘 퍼즐을 이미 깼으면 알리지 않아요
- 글꼴 다시 넣기: `python3 tools/fonts.py <나눔스퀘어네오 woff2 폴더>` (`npm pack nanumsquareneo@0.0.5`)

## 1.4에서 추가된 것
- **홈 화면 위젯** (`PangWidget.java`, `res/layout/widget.xml`, `res/xml/widget_info.xml`): 오늘의 퍼즐 완료 여부와 연속 일수. 누르면 오늘의 퍼즐이 바로 열려요(`open=daily` / `window.pangOpen('daily')`).
  게임은 첫 화면으로 올 때와 오늘의 퍼즐을 깰 때 `PangApp.widgetState(마지막날, 연속일수, 언어)`를 불러요. 밤 모드 색은 `values-night/colors.xml`.
- **영어 버전**: 한국어 문구는 그대로 두고, 언어가 영어면 `T()`가 `tools/i18n_en.tsv` 표로 바꿔요(창·알림 글·공유 그림·화면에 새로 생긴 글 모두).
  처음엔 폰 언어를 따르고, 설정 › 언어에서 바꿀 수 있어요(`save.lang`, 기기에만 저장).
  문구를 고치거나 추가하면: `python3 tools/build_i18n.py && python3 tools/fonts.py <woff2 폴더>`
- 안드로이드 쪽 글(앱 이름, 알림, 위젯)은 `res/values/strings.xml`(영어) / `res/values-ko/strings.xml`(한국어). 영어일 때 자랑하기는 카톡 대신 공유 목록이 떠요.
- 영어 개인정보처리방침: `privacy-en.html`
