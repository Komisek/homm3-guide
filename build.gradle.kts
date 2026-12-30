plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}

// "./gradlew testDebugUnitTest" is the one test command of this project. The plain Kotlin modules
// have no build variants, so give them an alias; otherwise their tests would be skipped silently.
subprojects {
    plugins.withId("org.jetbrains.kotlin.jvm") {
        tasks.register("testDebugUnitTest") {
            group = "verification"
            description = "Runs the unit tests of this plain Kotlin module."
            dependsOn("test")
        }
    }
}

// Regenerates app/src/main/assets/content from analysis/data and content/.
// Needs Python 3; the generated files are committed, so a normal build does not run it.
tasks.register<Exec>("generateContent") {
    group = "content"
    description = "Regenerates the bundled content JSON from analysis/data and content/."
    commandLine("python3", "tools/build_content.py")
}

tasks.register<Exec>("checkContent") {
    group = "content"
    description = "Checks the authored and generated content (citations, links, languages, private references)."
    commandLine("python3", "tools/check_content.py")
}
