// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// Release signing is read from keystore.properties (gitignored) or from environment variables.
// Neither the keystore nor its passwords belong in this repository.
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

fun signingValue(propertyKey: String, envKey: String): String? {
    val fromEnv = System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }
    val fromFile = keystoreProperties.getProperty(propertyKey)?.trim()?.takeIf { it.isNotEmpty() }
    return fromEnv ?: fromFile
}

fun resolveStoreFile(path: String): File {
    val candidate = File(path)
    return if (candidate.isAbsolute) candidate else rootProject.file(path)
}

val releaseStoreFile = signingValue("storeFile", "HOMM3_GUIDE_KEYSTORE")?.let { resolveStoreFile(it) }
val releaseStorePassword = signingValue("storePassword", "HOMM3_GUIDE_STORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "HOMM3_GUIDE_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "HOMM3_GUIDE_KEY_PASSWORD")
val hasReleaseSigning = releaseStoreFile != null &&
    releaseStoreFile.exists() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "cz.homm3guide"
    compileSdk = 36

    defaultConfig {
        applicationId = "cz.homm3guide"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.8.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            // Keeps release APKs comparable between checkouts.
            vcsInfo { include = false }
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    androidResources {
        // Only the two languages of the app; drops the translations bundled in the libraries.
        localeFilters += listOf("en", "cs")
    }
    bundle {
        // The language can be changed inside the app, so a bundle must always bring both of them.
        language { enableSplit = false }
    }
    lint {
        // Both languages are first-class: a string missing in one of them must fail the check.
        error += listOf("MissingTranslation", "ExtraTranslation")
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                // The screen tests run the whole app. Several classes at a time keep the suite short without filling the memory.
                it.maxHeapSize = "2g"
                it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 3).coerceIn(1, 4)
                it.systemProperty("content.dir", file("src/main/assets/content").absolutePath)
                it.systemProperty("screens.dir", layout.buildDirectory.dir("screens").get().asFile.absolutePath)
                it.systemProperty("robolectric.logging.enabled", "false")
            }
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

/** Puts LICENSE, NOTICE and the list of the libraries into the app, so that the About screen always fits the build. */
abstract class LegalAssets : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val texts: ConfigurableFileCollection

    /** Names as "group:module:version". */
    @get:Input
    abstract val libraries: ListProperty<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun write() {
        val folder = output.get().asFile.resolve("legal")
        folder.deleteRecursively()
        folder.mkdirs()
        for (text in texts) text.copyTo(folder.resolve("${text.name}.txt"))
        folder.resolve("libraries.txt").writeText(libraries.get().joinToString("\n", postfix = "\n"))
    }
}

/** Every library behind a component, directly or through another one. */
fun librariesOf(root: ResolvedComponentResult): List<String> {
    val seen = mutableSetOf(root)
    val open = ArrayDeque(listOf(root))
    while (open.isNotEmpty()) {
        for (dependency in open.removeFirst().dependencies) {
            if (dependency is ResolvedDependencyResult && seen.add(dependency.selected)) open.addLast(dependency.selected)
        }
    }
    // A "bom" only lists versions; nothing of it gets into the app.
    return seen.mapNotNull { it.id as? ModuleComponentIdentifier }.filter { !it.module.endsWith("-bom") }.map { it.displayName }.sorted()
}

androidComponents {
    onVariants { variant ->
        val legal = tasks.register<LegalAssets>("${variant.name}LegalAssets") {
            texts.from(rootProject.file("LICENSE"), rootProject.file("NOTICE"))
            libraries.set(variant.runtimeConfiguration.incoming.resolutionResult.rootComponent.map(::librariesOf))
        }
        variant.sources.assets?.addGeneratedSourceDirectory(legal, LegalAssets::output)
    }
}

dependencies {
    implementation(project(":rules-engine"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
}
