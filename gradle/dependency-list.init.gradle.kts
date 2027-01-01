// Списък на разрешените зависимости — преки и транзитивни — за tools/vulnerability_check.py.
// Само четене: не участва в build-а, пуска се изрично с „-I“ (виж скрипта и dependency-report.yml).
// Ред: обхват, група, име, версия, direct|transitive.
allprojects {
    tasks.register("dependencyList") {
        notCompatibleWithConfigurationCache("еднократен отчет")
        doLast {
            val folder = rootProject.file(System.getProperty("dependency.list") ?: "build/deps")
            folder.mkdirs()
            folder.resolve(path.substringBeforeLast(':').replace(':', '_').ifEmpty { "root" } + ".tsv").printWriter().use { out ->
                fun list(scope: String, configuration: Configuration) {
                    val result = configuration.incoming.resolutionResult
                    val direct = result.root.dependencies
                        .mapNotNull { (it as? org.gradle.api.artifacts.result.ResolvedDependencyResult)?.selected?.moduleVersion?.toString() }.toSet()
                    result.allComponents.mapNotNull { it.moduleVersion }.filter { it.version != "unspecified" }.forEach {
                        out.println(listOf(scope, it.group, it.name, it.version, if (it.toString() in direct) "direct" else "transitive").joinToString("\t"))
                    }
                }
                // Каквото влиза в изданията (Google Play и GitHub) и инструментите, с които се сглобяват.
                listOf("prodPlayRuntimeClasspath", "prodReleaseRuntimeClasspath").forEach { name ->
                    configurations.findByName(name)?.takeIf { it.isCanBeResolved }?.let { list(name, it) }
                }
                list("buildscript", buildscript.configurations.getByName("classpath"))
            }
        }
    }
}
