plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.animalsniffer)
}

group = "org.chyavorec"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        freeCompilerArgs.add("-Xjsr305=strict")
    }
    // Тестовете: runCurrent, advanceUntilIdle, StandardTestDispatcher… от kotlinx-coroutines-test са
    // още експериментални — без предупреждение за всяко извикване.
    target.compilations.named("test") {
        compileTaskProvider.configure { compilerOptions.optIn.add("kotlinx.coroutines.ExperimentalCoroutinesApi") }
    }
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.serialization.json)
    api(libs.okhttp)
    implementation(libs.jsoup)
    // Jsoup 1.22+ анотира API-то си с JSpecify (nullability) — нужни са при компилиране.
    compileOnly(libs.jspecify)

    // API-то на Android 8 (API 26): JVM тестовете не хващат Java 9+ методи (напр. List.of,
    // String.isBlank), а те падат на стария телефон. Проверката — animalsnifferMain (виж по-долу).
    signature("net.sf.androidscents.signature:android-api-level-26:8.0.0_r2@signature")

    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
}

tasks.test {
    useJUnit()
    // Класовете — в до 2 JVM (MockWebServer е на случаен порт).
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 2)
    // Имена на файлове на кирилица (FileDownloaderTest): в среда без UTF-8 локал (LANG/LC_ALL празни —
    // sun.jnu.encoding=ANSI_X3.4-1968) JVM ги записва като „?“. На Linux тестовете вървят с C.UTF-8;
    // където средата вече е UTF-8 (CI, macOS), нищо не се променя.
    val jnu = System.getProperty("sun.jnu.encoding").orEmpty()
    if (System.getProperty("os.name").orEmpty().startsWith("Linux") && !jnu.equals("UTF-8", ignoreCase = true)) {
        environment("LC_ALL", "C.UTF-8")
    }
}

// Само основният код (тестовете вървят на JVM). Върви с `test` — така и в CI (android.yml пуска
// `../gradlew test` в shared), и локално.
animalsniffer {
    sourceSets = listOf(project.sourceSets.main.get())
}
tasks.test { dependsOn(tasks.named("animalsnifferMain")) }

// Тест, който виси: името му и thread dump след 5 мин, вместо да чака края на задачата в CI.
apply(from = file("../gradle/test-timeout.gradle.kts"))
