// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(17)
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
