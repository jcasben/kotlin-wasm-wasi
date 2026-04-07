@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform") version "2.3.20"
}

group = "es.jcasben"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    wasmWasi {
        binaries.executable()
        nodejs()
    }

    sourceSets {
        val wasmWasiMain by getting {
            dependencies {}
        }
    }
}

tasks.register<Exec>("runWasm") {
    group = "application"
    description = "Compiles and runs the Wasm/WASI application using Node.js"
    dependsOn("assemble")

    executable = "wasmtime"

    val wasmFile = layout.buildDirectory.file("compileSync/wasmWasi/main/productionExecutable/kotlin/kotlin-wasm-wasi.wasm")
    args(
        "-W", "gc=y",
        "-W", "exceptions=y",
        "-W", "function-references=y",
        wasmFile.get().asFile.absolutePath
    )

    standardInput = System.`in`
}