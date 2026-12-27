# 파크골프 스코어카드 — Android 앱 프로젝트

`mini-apps/park-golf/index.html` 웹 앱을 그대로 WebView에 담은 네이티브 Android Gradle 프로젝트입니다.
Node.js, Capacitor, 셸 스크립트 없이 **Android Studio에서 바로 열어 빌드**할 수 있습니다.

## 기본 정보

| 항목 | 값 |
|---|---|
| 앱 이름 | 파크골프 스코어카드 |
| applicationId (패키지) | `com.systemworks.parkgolf` |
| versionCode / versionName | `1` / `1.0.0` |
| minSdk / targetSdk / compileSdk | `24` (Android 7.0) / `35` (Android 15) / `35` |
| 언어 / 프레임워크 | Kotlin, AndroidX (core-ktx, activity-ktx) |
| 필요한 JDK | 17 (Android Studio 내장 JDK 사용 가능) |
| Gradle / AGP / Kotlin | 8.9 / 8.7.3 / 2.0.21 |
| 권한 | **없음** (INTERNET 권한도 요청하지 않음) |

## 폴더 구조

```
android-project/
├── .github/workflows/build-aab.yml       # GitHub Actions 자동 AAB 빌드
├── .gitignore
├── build.gradle.kts                      # 플러그인 버전 선언
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat                 # Gradle Wrapper 스크립트
├── gradle/wrapper/                       # Wrapper JAR + 배포판 설정 (Gradle 8.9)
├── README.md
└── app/
    ├── build.gradle.kts                  # applicationId, 버전, 서명 설정
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/systemworks/parkgolf/MainActivity.kt
        ├── assets/index.html             # 앱 화면 전체 (단일 HTML, 오프라인)
        └── res/
            ├── values/strings.xml        # 앱 이름
            ├── values/colors.xml         # 브랜드 색상 (#ea580c / #fff7ed)
            ├── values/themes.xml         # 액션바 없는 밝은 테마
            ├── mipmap-anydpi-v26/        # 적응형 아이콘 (Android 8.0+)
            ├── mipmap-mdpi … mipmap-xxxhdpi/  # 레거시 런처 아이콘
            └── mipmap-xxxhdpi/ic_launcher_foreground.png
```

## 1. Android Studio에서 열기

1. **Android Studio**를 실행합니다 (Ladybug 2024.2 이상 권장 — AGP 8.7 / compileSdk 35 지원).
2. **File → Open…** → 이 `android-project` 폴더를 선택합니다.
3. 첫 동기화(Gradle Sync) 때 Gradle 8.9와 AndroidX 라이브러리를 인터넷에서 자동으로 내려받습니다.
   (이 과정에는 인터넷 연결이 필요합니다. 빌드된 앱 자체는 오프라인으로 동작합니다.)
4. 에뮬레이터를 만들거나 USB 디버깅을 켠 Android 기기를 연결한 뒤 **Run ▶ (Shift+F10)** 으로 실행합니다.

### 앱 화면 동작 확인 포인트

- [새 게임]에서 18홀·2명을 설정하고 타수를 입력한 뒤 **앱을 완전히 종료했다가 다시 실행**했을 때 입력값이 유지되는지 확인합니다 (`localStorage`).
- 화면을 회전해도 입력 상태가 유지되는지 확인합니다 (`configChanges` + 저장소).
- 뒤로 가기 버튼: 웹뷰 이동 기록이 있으면 뒤로 이동, 없으면 앱이 종료됩니다.

## 2. 서명된 AAB 만들기 (Android Studio GUI)

Google Play는 **서명된 Android App Bundle(.aab)** 업로드를 요구합니다.

1. 메뉴에서 **Build → Generate Signed Bundle / APK…** 를 선택합니다.
2. **Android App Bundle**을 선택하고 **Next**.
3. **Create new…** 를 눌러 업로드 키(키스토어)를 새로 만듭니다.
   - Key store path: 예) `android-project/upload-keystore.jks`
   - Password / Confirm: 키스토어 비밀번호 (잘 기록해 둡니다)
   - Key Alias: 예) `upload`
   - Key password: 키 비밀번호
   - Validity: **25년 이상** (예: 30)
   - Certificate: 이름/조직은 임의로 입력해도 됩니다 (예: `SYSTEM WORKS`)
4. **Next** → **release** 빌드 변형 선택 → **Finish**.
5. 빌드가 끝나면 `app/release/app-release.aab` 파일이 생성됩니다.
   (경로: `android-project/app/release/app-release.aab`)

> **중요**
> - `upload-keystore.jks` 파일과 비밀번호는 **절대 분실하지 마세요.** Play 앱 서명(Play App Signing)을 사용하더라도 이후 업데이트에 이 업로드 키가 계속 필요합니다.
> - 키스토어 파일과 비밀번호는 GitHub 등 공개 저장소에 **올리지 마세요.** (`.gitignore`에 `*.jks`, `keystore.properties`가 제외되어 있습니다.)
> - 비밀번호를 잃어버리면 새 키로 재등록해야 하므로 안전한 곳(비밀번호 관리자 등)에 보관하세요.

## 3. 명령줄(CLI)로 서명된 AAB 빌드하기 (선택)

Android Studio 없이도 터미널에서 빌드할 수 있습니다. JDK 17이 필요합니다.

### 3-1. 키스토어 생성 (이미 GUI에서 만들었다면 건너뛰기)

```bash
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 \
  -validity 10000 -alias upload
```

### 3-2. `keystore.properties` 작성

`android-project/` 폴더(프로젝트 루트)에 `keystore.properties` 파일을 만듭니다.
`storeFile`은 프로젝트 루트 기준 상대 경로(또는 절대 경로)입니다.

```properties
storeFile=upload-keystore.jks
storePassword=키스토어_비밀번호
keyAlias=upload
keyPassword=키_비밀번호
```

### 3-3. 빌드

```bash
# macOS / Linux
cd android-project
./gradlew bundleRelease

# Windows
cd android-project
gradlew.bat bundleRelease
```

결과물: `app/build/outputs/bundle/release/app-release.aab`

> `keystore.properties`가 없으면 release 빌드는 서명되지 않은 상태로 생성됩니다. Play Console에는 반드시 **서명된** AAB를 올리세요.

## 4. GitHub Actions로 자동 빌드하기 (선택)

`.github/workflows/build-aab.yml`이 포함되어 있습니다. 이 `android-project` 폴더를 GitHub 저장소의 **루트**로 올리면
푸시(main/master, `v*` 태그) 또는 수동 실행 시 **디버그 APK**(폰에 바로 설치)와 `.aab`(Play 스토어 업로드용)를 함께 빌드합니다.

### 4-1. 시크릿 등록

GitHub 저장소 → **Settings → Secrets and variables → Actions → New repository secret** 에서 아래 4개를 등록합니다.

| 시크릿 이름 | 값 |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | `upload-keystore.jks` 파일을 Base64로 인코딩한 문자열 |
| `ANDROID_KEYSTORE_PASSWORD` | 키스토어 비밀번호 |
| `ANDROID_KEY_ALIAS` | 키 별칭 (예: `upload`) |
| `ANDROID_KEY_PASSWORD` | 키 비밀번호 |

Base64 인코딩 방법:

```bash
# macOS
base64 -i upload-keystore.jks | tr -d '\n' | pbcopy

# Linux
base64 -w0 upload-keystore.jks

# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("upload-keystore.jks")) | Set-Clipboard
```

### 4-2. 빌드 실행 및 다운로드

1. GitHub 저장소 → **Actions** 탭 → **Build Android APK & AAB** → **Run workflow**.
2. 완료되면 실행 결과 페이지 하단 **Artifacts**에서 두 가지를 내려받습니다.
   - `parkgolf-apk` → `app-debug.apk` (폰에 바로 설치해 바로 사용)
   - `parkgolf-aab` → 서명 시크릿이 등록되어 있으면 `app-release.aab` (서명된 릴리스), 시크릿이 없으면 경고와 함께 `app-debug.aab` (디버그)가 생성됩니다. Play 업로드용으로는 시크릿을 등록하세요.

## 5. 앱 내용 수정하기

앱의 화면과 로직은 모두 `app/src/main/assets/index.html` 한 파일에 있습니다.
원본은 `mini-apps/park-golf/index.html`이며, 수정 후 아래처럼 복사하면 됩니다.

```bash
cp mini-apps/park-golf/index.html android-project/app/src/main/assets/index.html
```

HTML 안의 `localStorage` 키(`pg_course`, `pg_holes_mode`, `pg_player_count`, `pg_player_N`, `pg_par_N`, `pg_score_P_H`, `pg_history`)와
`sessionStorage` 키(`pg_current_hole`, `pg_active_tab`)는 그대로 유지되므로 기존 사용자 데이터와 호환됩니다.

## 6. 업데이트 출시 시 버전 올리기

`app/build.gradle.kts`의 `defaultConfig`에서:

```kotlin
versionCode = 2          // 매 업로드마다 반드시 +1 (Play 스토어가 거부하는 것을 방지)
versionName = "1.0.1"    // 사용자에게 보이는 버전 이름
```

## 7. MainActivity 동작 요약

- `file:///android_asset/index.html`을 WebView로 로드합니다.
- `javaScriptEnabled = true`, `domStorageEnabled = true` → 스코어·이름·기록이 `localStorage`에 영구 저장됩니다.
- `allowFileAccess = true` (asset 로드용), 외부 URL 이동은 `shouldOverrideUrlLoading`에서 차단합니다.
- `enableEdgeToEdge()` + `WindowInsets` 패딩으로 Android 15(API 35)에서도 상태 표시줄·내비게이션 바·키보드에 내용이 가려지지 않습니다.
- 뒤로 가기: `WebView.canGoBack()`이면 `goBack()`, 아니면 앱 종료.
- `AndroidManifest.xml`에 권한을 선언하지 않습니다(인터넷·저장소·위치 등 없음).
