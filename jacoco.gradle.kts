apply(plugin = "jacoco")

// Type-safe catalog accessors are not available in script plugins
val libs = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

configure<JacocoPluginExtension> {
    toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

// A list of directories which should be included in coverage report
val coverageSourceDirs = listOf("src/main/java", "src/main/kotlin")
// A list of files which should be excluded from coverage report since they are generated and/or framework code
val coverageExcludeFiles = listOf(
    "**/R.class",
    "**/R\$*.class",
    "**/com/android/**/*.*",
    "**/BuildConfig.class",
    "**/*Activity*.class",
    "**/*Fragment*.class",
    "**/*Receiver.class",
    "**/*Manifest*.class",
    "**/*Application*.class",
    "**/com/phicdy/mycuration/data/db/*.*",
    "**/com/phicdy/mycuration/data/repository/*.*",
    "**/com/phicdy/mycuration/di/*.*",
    "**/com/phicdy/mycuration/domain/alarm/*.*",
    "**/com/phicdy/mycuration/data/filter/Filter.class",
    "**/com/phicdy/mycuration/data/filter/FilterFeedRegistration.class",
    "**/com/phicdy/mycuration/data/rss/Article.class",
    "**/com/phicdy/mycuration/data/rss/Curation.class",
    "**/com/phicdy/mycuration/data/rss/CurationCondition.class",
    "**/com/phicdy/mycuration/data/rss/CurationSelection.class",
    "**/com/phicdy/mycuration/data/rss/Feed*",
    "**/com/phicdy/mycuration/domain/task/GetFeedIconTask*",
    "**/com/phicdy/mycuration/domain/task/HatenaBookmarkApi*",
    "**/com/phicdy/mycuration/tracker/*.*",
)
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "Reporting"
    description = "Generate Jacoco coverage reports after running tests."
    reports {
        xml.required = true
        html.required = true
        csv.required = false
    }
    val intermediates = layout.buildDirectory.dir("intermediates").get()
    classDirectories.setFrom(
        fileTree(intermediates.dir("javac/debug/compileDebugJavaWithJavac/classes")) {
            exclude(coverageExcludeFiles)
        },
        // Kotlin classes compiled by AGP 9's built-in Kotlin support
        fileTree(intermediates.dir("built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            exclude(coverageExcludeFiles)
        },
        // Kotlin classes compiled by the Kotlin Gradle plugin (before AGP 9)
        fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
            exclude(coverageExcludeFiles)
        },
    )
    sourceDirectories.setFrom(files(coverageSourceDirs))
    executionData.setFrom(files(layout.buildDirectory.file("jacoco/testDebugUnitTest.exec")))
}
