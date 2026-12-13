// API-то на Android 8 (API 26) за основния код на shared: JVM тестовете не хващат Java 9+ методи
// (напр. List.of, Optional.isEmpty), а те падат на стария телефон. Проверката (animal-sniffer)
// върви само с -PapiCheck=true — в CI (android.yml, тестовете на shared). Приставката се тегли
// от Maven Central само тогава: сглобяването на приложението и изданията не зависят от нея
// (иначе отказ на Maven Central при изтеглянето ѝ спираше и build, и lint, и release).
buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("ru.vyarus:gradle-animalsniffer-plugin:2.0.1") }
}
// По клас, не по id: id-то от buildscript на приложен скрипт не се намира.
apply<ru.vyarus.gradle.plugin.animalsniffer.AnimalSnifferPlugin>()

dependencies {
    "signature"("net.sf.androidscents.signature:android-api-level-26:8.0.0_r2@signature")
}

// Само основният код (тестовете вървят на JVM).
extensions.getByName("animalsniffer").withGroovyBuilder {
    setProperty("sourceSets", listOf(extensions.getByType<SourceSetContainer>().getByName("main")))
}
tasks.named("test") { dependsOn(tasks.named("animalsnifferMain")) }
