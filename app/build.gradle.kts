import java.util.Properties

// AGP 9: вграденият Kotlin (без плъгина org.jetbrains.kotlin.android).
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    // Baseline/Startup профил, генериран от :baselineprofile (виж блока baselineProfile по-долу).
    alias(libs.plugins.baselineprofile)
    // Firebase: чете app/src/prod/google-services.json (само prod — виж googleServices по-долу).
    alias(libs.plugins.google.services)
    // Crashlytics: номерът на билда и — само при издание — файлът за разчитане на стека (виж crashlyticsMapping).
    alias(libs.plugins.firebase.crashlytics)
}

/*
 * Конфигурация (виж .env.example). Приоритет:
 * 1) променлива на средата, 2) -P свойство на Gradle, 3) файл .env в корена, 4) стойност по подразбиране.
 * Тайни (пароли за подписване, бъдещи API ключове) НЕ се пазят в Git.
 */
val dotEnv = Properties().apply {
    val f = rootProject.file(".env")
    if (f.exists()) f.readLines(Charsets.UTF_8)
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains('=') }
        .forEach { line -> setProperty(line.substringBefore('=').trim(), line.substringAfter('=').trim().trim('"')) }
}

fun config(name: String, default: String = ""): String =
    System.getenv(name)?.takeIf { it.isNotBlank() }
        ?: (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() }
        ?: dotEnv.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: default

fun String.quoted() = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val siteBaseUrl = config("API_BASE_URL", "https://chyavorec.org")
// Каталогът: клонът `katalog` (InvLib 2.4.85+ го обновява с един-единствен commit), а
// `main` — само резервно, докато клонът не съществува (вж. GitHubCatalogService).
val catalogUrls = config(
    "CATALOG_URLS",
    "https://raw.githubusercontent.com/plam4o4o-source/yavorec-katalog/katalog/katalog.json|" +
        "https://cdn.jsdelivr.net/gh/plam4o4o-source/yavorec-katalog@katalog/katalog.json",
)
val catalogLegacyUrls = config(
    "CATALOG_LEGACY_URLS",
    "https://raw.githubusercontent.com/plam4o4o-source/yavorec-katalog/main/katalog.json|" +
        "https://cdn.jsdelivr.net/gh/plam4o4o-source/yavorec-katalog@main/katalog.json",
)
// Мостът за онлайн достъп на читатели (сайтът на читалището, Vercel). Приложението
// е само за библиотеката в Яворец — кодът „yavorec“ е фиксиран тук.
val inflibApiUrl = config("INFLIB_API_URL", "https://chyavorec.org/api/invlib/yavorec")
// Автоматично обновяване извън Google Play: update.json към последното GitHub Release.
// Само в BuildConfig на build-овете извън Play (виж androidComponents → selfUpdate по-долу).
val updateManifestUrl = config(
    "UPDATE_MANIFEST_URL",
    "https://github.com/plam4o4o-source/ch-app/releases/latest/download/update.json",
)
// ABI-та на release/play build-овете (виж buildTypes); debug пази всички — за емулаторите.
val releaseAbis = listOf("arm64-v8a", "armeabi-v7a")

val crashlyticsMapping = System.getenv("CRASHLYTICS_MAPPING_UPLOAD") == "true"

android {
    namespace = "org.chyavorec.app"
    // Android 17 с второстепенното ниво на API 37.1: Compose 1.13 (BOM 2026.11+) го изисква при
    // компилиране (checkAarMetadata). targetSdk остава 37 — поведението по време на работа не се мени.
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "org.chyavorec.app"
        minSdk = 26
        targetSdk = 37
        versionCode = config("VERSION_CODE", "1").toInt()
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "SITE_BASE_URL", siteBaseUrl.quoted())
        buildConfigField("String", "CATALOG_URLS", catalogUrls.quoted())
        buildConfigField("String", "CATALOG_LEGACY_URLS", catalogLegacyUrls.quoted())
        buildConfigField("String", "INFLIB_API_URL", inflibApiUrl.quoted())
    }

    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            buildConfigField("String", "APP_ENV", config("APP_ENV", "development").quoted())
            // В dev по подразбиране читателските екрани работят с ясно маркирани демо данни.
            buildConfigField("boolean", "USE_MOCK_DATA", config("USE_MOCK_DATA", "true").toBoolean().toString())
        }
        create("prod") {
            dimension = "env"
            buildConfigField("String", "APP_ENV", "\"production\"")
            // Production НИКОГА не използва демо данни: флагът е твърдо false,
            // а демо реализациите не съществуват в prod source set-а (src/dev).
            buildConfigField("boolean", "USE_MOCK_DATA", "false")
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = config("SIGNING_STORE_FILE")
            if (storeFilePath.isNotEmpty()) {
                storeFile = file(storeFilePath)
                storePassword = config("SIGNING_STORE_PASSWORD")
                keyAlias = config("SIGNING_KEY_ALIAS")
                keyPassword = config("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Файлът на R8 за четлив стек в Crashlytics се качва само при издание от CI (release.yml) — локалните и
            // пробните build-ове не пращат нищо и минават без мрежа и без google-services.json.
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> { mappingFileUploadEnabled = crashlyticsMapping }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (config("SIGNING_STORE_FILE").isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
            // Само ARM (реалните телефони): без x86/x86_64 native библиотеки в APK-а.
            // Debug пази всички ABI — за емулаторите.
            ndk {
                abiFilters += releaseAbis
                // Символите на native библиотеките влизат в AAB-а (BUNDLE-METADATA), ако ги има —
                // Google Play ги взема сам за отчетите за сривове и ANR. Сегашните .so от AndroidX
                // (graphics-path, DataStore) идват вече без символи.
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
        // Същото като release, но за Google Play: без самообновяване и без
        // разрешението REQUEST_INSTALL_PACKAGES (правилата на Play го забраняват —
        // там обновяването е от самия Google Play). Виж src/play/AndroidManifest.xml.
        create("play") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            // initWith копира и ndk.abiFilters; повторено изрично за яснота (множество — без дубликати).
            ndk {
                abiFilters += releaseAbis
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> { mappingFileUploadEnabled = crashlyticsMapping }
        }
        // Вариантите за профила и измерванията (benchmarkRelease, nonMinifiedRelease — създава ги androidx.baselineprofile):
        // без това Crashlytics качва и техния файл на R8, а там няма google-services.json и build-ът спира.
        matching { it.name.startsWith("benchmark") || it.name.startsWith("nonMinified") }.configureEach {
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> { mappingFileUploadEnabled = false }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        isCoreLibraryDesugaringEnabled = false
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "META-INF/versions/9/previous-compilation-data.bin",
            // Метаданни, ненужни по време на работа (kotlin-reflect не се ползва;
            // META-INF/services/** и *.kotlin_module остават).
            "kotlin/**",
            "DebugProbesKt.bin",
            "META-INF/*.version",
            "META-INF/androidx/**",
            "/*.properties",
            // Описанията на protobuf (от Firebase) са за генератори на код; по време на работа не се четат (~45 KB).
            "**/*.proto",
            "**/*.proto.bin",
        )
    }

    androidResources {
        @Suppress("UnstableApiUsage")
        generateLocaleConfig = false
        // Само езиците на приложението: махат се преводите на библиотеките (Material,
        // услугите на Google Play…) за десетки други езици — по-малък APK/AAB.
        localeFilters += listOf("bg", "en")
        // Списъкът с публични суфикси на OkHttp (~130 KB) трябва само за бисквитки и
        // HttpUrl.topPrivateDomain() — приложението не ползва нито едното (няма CookieJar).
        @Suppress("UnstableApiUsage")
        ignoreAssetsPatterns += "!PublicSuffixDatabase.list"
        // Шрифтовете (res/font) — некомпресирани в APK-а: системата ги ползва направо от файла (mmap),
        // без разархивиране в паметта за всеки процес (~580 KB за шестте). На всички версии: Android 8–10 —
        // Asset::getBuffer (AssetManager), от Android 11 — Font.Builder → openNonAssetFd + FileChannel.map;
        // компресиран файл и двата пътя разархивират в паметта (по копие във всеки процес). APK-ът е с ~365 KB по-голям.
        noCompress += "ttf"
    }

    // Езикът се сменя и в самото приложение (Android 8–12: util/AppLanguage) —
    // и двата езика трябва да са в базовия APK, не в отделни езикови части на AAB.
    bundle {
        language {
            enableSplit = false
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
        warningsAsErrors = false
        // Проверките за „по-нова версия“ зависят от мрежата и не са грешки в кода.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }
}

/*
 * Firebase е само в prod (org.chyavorec.app): файлът app/src/prod/google-services.json. За dev
 * (org.chyavorec.app.dev) няма регистрирано приложение — задачата му не спира build-а. Без файла в prod
 * build-ът минава без известия през Firebase, но release.yml отказва издание без него (docs/PUSH.md).
 */
googleServices {
    missingGoogleServicesStrategy = com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy.IGNORE
}

androidComponents {
    // Play build има смисъл само за production.
    beforeVariants { v ->
        if (v.buildType == "play" && v.productFlavors.any { it.second == "dev" }) v.enable = false
    }
    onVariants { v ->
        // Google Play build-ът и производните му (nonMinifiedPlay, benchmarkPlay на плъгина за
        // Baseline профила): кодът за самообновяване изобщо не се компилира — правилата на Play
        // забраняват приложението да се обновява само. Там е празната реализация (src/noSelfUpdate);
        // във всички останали (debug — за тестовете, release — APK-ът от GitHub) — истинската
        // (src/selfUpdate: AppUpdater, PackageInstaller, диалогът и настройките), както и адресът
        // на update.json. CI проверява dex-а на AAB-а (android.yml, „Verify … Play manifest“).
        val playBuild = v.buildType.orEmpty().endsWith("play", ignoreCase = true)
        v.sources.kotlin?.addStaticSourceDirectory(if (playBuild) "$projectDir/src/noSelfUpdate/kotlin" else "$projectDir/src/selfUpdate/kotlin")
        if (!playBuild) {
            v.buildConfigFields?.put(
                "UPDATE_MANIFEST_URL",
                com.android.build.api.variant.BuildConfigField("String", updateManifestUrl.quoted(), "update.json на последното GitHub Release"),
            )
        }
        // App Check: официалният Debug Provider — само в prodDebug; всички останали prod build-ове (GitHub,
        // Google Play, измерванията) — Play Integrity. Кодът и библиотеката за debug не стигат до издание.
        if (v.flavorName == "prod") {
            v.sources.kotlin?.addStaticSourceDirectory(if (v.buildType == "debug") "$projectDir/src/appCheckDebug/kotlin" else "$projectDir/src/appCheckPlay/kotlin")
        }
        // Самообновяване от GitHub Releases: само в prodRelease (APK за директно инсталиране).
        val selfUpdate = v.buildType == "release" && v.flavorName == "prod"
        v.buildConfigFields?.put(
            "SELF_UPDATE",
            com.android.build.api.variant.BuildConfigField("boolean", selfUpdate.toString(), "Обновяване от GitHub Releases"),
        )
        // APK-ът от GitHub (prodRelease): native библиотеките компресирани (useLegacyPackaging;
        // при инсталиране се разархивират) — ~100 KB по-малко за изтегляне, без подравняването
        // на некомпресираните .so. AAB-ът за Play (prodPlay) остава както е — Play сам решава.
        if (selfUpdate) v.packaging.jniLibs.useLegacyPackaging.set(true)
        // Схемите на Room като assets само в debug — за MigrationTestHelper в тестовете с
        // Robolectric (Room Gradle плъгинът ги добавя само към androidTest). Не са в release.
        if (v.buildType == "debug") v.sources.assets?.addStaticSourceDirectory("$projectDir/schemas")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        // Стабилните по поведение, но още маркирани като експериментални Compose API
        // (TopAppBar scroll behavior, PullToRefreshBox, FlowRow, Pager).
        optIn.addAll(
            "androidx.compose.material3.ExperimentalMaterial3Api",
            "androidx.compose.foundation.ExperimentalFoundationApi",
            "androidx.compose.foundation.layout.ExperimentalLayoutApi",
            "androidx.compose.animation.ExperimentalSharedTransitionApi",
        )
    }
}

/*
 * Compose компилатор: стабилни типове извън модула (домейн моделите от :shared, java.time,
 * колекциите) — виж compose-stability.conf. Отчети за стабилност/skippability:
 *     ./gradlew :app:compileProdReleaseKotlin -PcomposeReports=true --rerun
 * → app/build/compose_compiler/ (в CI: стъпката „Compose compiler reports“ в android.yml).
 */
composeCompiler {
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose-stability.conf"))
    if (providers.gradleProperty("composeReports").orNull == "true") {
        reportsDestination.set(layout.buildDirectory.dir("compose_compiler"))
        metricsDestination.set(layout.buildDirectory.dir("compose_compiler"))
    }
}

/*
 * Baseline + Startup профил (androidx.baselineprofile). Генерира се ръчно/в CI, не при
 * всеки build:
 *     ./gradlew :app:generateBaselineProfile        (нужен е емулатор/устройство, API 33+)
 * С mergeIntoMain плъгинът създава само общата задача (без generateProdRelease…).
 * Пише app/src/main/generated/baselineProfiles/{baseline-prof,startup-prof}.txt; профилът
 * важи за всички release варианти (prodRelease, prodPlay, devRelease), а се генерира само
 * от prodRelease (реални данни, без демо) чрез build типа nonMinifiedRelease, който
 * плъгинът създава. Генерираният профил е в хранилището (замени ръчния с wildcard правила);
 * обновява го Auto release преди издание, ако кодът е променян (.github/workflows/baseline-profile.yml).
 */
baselineProfile {
    mergeIntoMain = true
    automaticGenerationDuringBuild = false
    saveInSrc = true
    // R8 подрежда DEX-а по Startup профила (startup-prof.txt) — по-малко page fault-и при старт.
    dexLayoutOptimization = true
    // Само prodRelease има генератор (зависимост); сливането в main покрива и prodPlay/devRelease.
    variants.create("prodRelease") { from(project(":baselineprofile")) }
}

androidComponents {
    // Build типовете за генериране/измерване (nonMinifiedRelease, benchmarkRelease, … — създава
    // ги плъгинът с initWith(release)) са само за емулатор/устройство и не се публикуват: без
    // ограничението до ARM, за да вървят на x86_64 емулатора в CI без превод на ARM код.
    finalizeDsl { ext ->
        ext.buildTypes
            .filter { it.name.startsWith("nonMinified") || it.name.startsWith("benchmark") }
            .forEach { it.ndk.abiFilters.clear() }
    }
}

// Схемата на Room се пази в Git (за проверка на миграциите); плъгинът разделя
// изхода по вариант, така че dev/prod не пишат едновременно в един файл.
room {
    schemaDirectory("$projectDir/schemas")
}

// Android SDK-тата на Robolectric (android-all-instrumented) — през Gradle: с повторните му опити и
// в кеша на setup-gradle (клоновете го четат от main), а не от Maven Central по време на тестовете
// (там без повторен опит: 429 → „Failed to fetch maven artifact“). Robolectric върви offline срещу
// тях. Версиите — от DefaultSdkProvider на Robolectric 4.18.1 (populateSdks:
// „<android>-robolectric-<build>“, а суфиксът „-i<N>“ — PREINSTRUMENTED_VERSION): при нова версия
// на Robolectric (сменя build-а, напр. 4.18: 15 и 16 → „…-2“) или ново SDK в @Config /
// robolectric.properties — и тук (иначе тестът пада с „Unable to locate dependency:
// …android-all-instrumented-…“). Проверка: DefaultSdkProvider.java в robolectric-<версия>-sources.jar.
val robolectricSdks = mapOf(
    // Android 8 — за грешките, които се виждат само там (напр. фокусът при прибиране на търсенето).
    26 to "8.0.0_r4-robolectric-r1",
    30 to "11-robolectric-6757853",
    34 to "14-robolectric-10818077",
    35 to "15-robolectric-14663667-2",
    36 to "16-robolectric-13921718-2",
)
// PREINSTRUMENTED_VERSION на DefaultSdkProvider (4.17 и 4.18.1: 7).
val robolectricInstrumentation = "i7"
// По конфигурация за всяко SDK: в една Gradle би оставил само най-новата версия на модула.
val robolectricSdkJars = robolectricSdks.map { (api, version) ->
    val scope = configurations.dependencyScope("robolectricSdk$api")
    dependencies.add(scope.name, "org.robolectric:android-all-instrumented:$version-$robolectricInstrumentation")
    configurations.resolvable("robolectricSdk${api}Jar") {
        extendsFrom(scope.get())
        isTransitive = false
    }
}
val robolectricJarsDir = layout.buildDirectory.dir("robolectric-jars")
val robolectricJars = tasks.register<Sync>("robolectricJars") {
    from(robolectricSdkJars)
    into(robolectricJarsDir)
}

tasks.withType<Test>().configureEach {
    // Robolectric: SDK-тата от robolectricJars (виж по-горе), без сваляне по време на теста.
    inputs.files(robolectricJars).withPropertyName("robolectricJars").withPathSensitivity(PathSensitivity.NAME_ONLY)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricJarsDir.get().asFile.absolutePath)
    // Снимките от ScreenshotTest са изход на теста — връщат се и от кеша на Gradle.
    outputs.dir(layout.buildDirectory.dir("reports/screenshots"))
    // Robolectric (SDK 36) на JDK 25 чете jdk.internal.access чрез reflection.
    jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED", "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
    // Класовете — в до 2 JVM (CI: 4 ядра / 16 GB). Снимките са с различни имена, портовете на
    // MockWebServer — случайни, а файловете на Robolectric — във временни папки на теста.
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 2)
    // Robolectric със снимки на Compose — до ~2 GB; изрично, а не 1/4 от паметта за всяка JVM.
    maxHeapSize = "2g"
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStackTraces = true
        showStandardStreams = true
    }
}

// Тест, който виси: името му и thread dump след 5 мин, вместо да чака края на задачата в CI.
apply(from = rootProject.file("gradle/test-timeout.gradle.kts"))

// Едни и същи библиотеки при всяко сглобяване: динамична („1.+“) или променяща се (-SNAPSHOT) версия — и
// от чужда библиотека — спира build-а, вместо тихо да смени приложението.
configurations.configureEach { resolutionStrategy.failOnNonReproducibleResolution() }

// Зависимости само за prodDebug — AGP създава конфигурацията по-късно, затова се заявява тук.
val prodDebugImplementation: Configuration = configurations.create("prodDebugImplementation")

dependencies {
    implementation("org.chyavorec:shared")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.browser)
    // Цветове от корицата на книгата (Palette) за екрана с детайлите.
    implementation(libs.androidx.palette.ktx)
    // Инсталира Baseline профила при инсталиране от извън Google Play (по-бърз старт).
    implementation(libs.androidx.profileinstaller)
    // JankStats: плавността по екрани — само в локалната „Диагностика“ (виж diagnostics/AppPerf).
    implementation(libs.androidx.metrics.performance)
    // Мениджърът на пароли (вход с едно докосване); картата и ПИН-ът се пазят от системата.
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.animation)
    // RoundedPolygon + Morph: избраният раздел „разцъфва“ от хапче в осморъка.
    implementation(libs.androidx.graphics.shapes)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.test.manifest)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    // Lottie: анимациите на смислените моменти (ui/components/Lottie.kt). Без AppCompat — той трябва
    // само на LottieAnimationView (изгледите), а приложението е изцяло Compose; R8 маха изгледа
    // (виж -dontwarn в proguard-rules.pro). Lottie е само Java/Kotlin — без .so (16 KB страници).
    implementation(libs.lottie.compose) {
        exclude(group = "androidx.appcompat")
    }
    // ZXing: генериране на баркодовете на картата.
    implementation(libs.zxing.core)
    // Скенер на баркодове (ISBN / инвентарен номер): прозорецът и камерата са на Google Play
    // услугите — приложението получава само разчетения код (без разрешение за камера).
    implementation(libs.play.services.code.scanner)

    // Firebase (безплатният план, само prod): известията от читалището и App Check. Без Analytics,
    // Firestore, Authentication, Storage и реклами — CI проверява манифеста (android.yml).
    "prodImplementation"(platform(libs.firebase.bom))
    "prodImplementation"(libs.firebase.messaging)
    // Дистанционни настройки; сривове и бързодействие — само със съгласие (docs/FIREBASE.md). Без Analytics.
    "prodImplementation"(libs.firebase.config)
    "prodImplementation"(libs.firebase.crashlytics)
    "prodImplementation"(libs.firebase.perf)
    "prodImplementation"(libs.firebase.appcheck.playintegrity)
    prodDebugImplementation(libs.firebase.appcheck.debug)

    testImplementation(kotlin("test"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.androidx.work.testing)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.okhttp.tls)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
}
