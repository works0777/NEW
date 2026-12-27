// 최상위 빌드 스크립트: 플러그인 버전만 선언한다.
// Android Gradle Plugin 8.7.3은 Gradle 8.9 이상, JDK 17을 필요로 한다.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
