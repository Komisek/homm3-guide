// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    api(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

tasks.test {
    // The tests validate the content that is really shipped in the APK.
    val assets = rootProject.file("app/src/main/assets/content")
    inputs.files(fileTree(assets)).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("content.dir", assets.absolutePath)
}
