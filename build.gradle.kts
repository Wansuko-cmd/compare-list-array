import org.gradle.nativeplatform.platform.internal.DefaultNativePlatform

plugins {
    kotlin("multiplatform") version "2.4.10"
    kotlin("plugin.allopen") version "2.4.10"
    id("org.jetbrains.kotlinx.benchmark") version "0.5.0"
}

repositories {
    mavenCentral()
}

allOpen {
    annotation("org.openjdk.jmh.annotations.State")
}

val hostOs = DefaultNativePlatform.getCurrentOperatingSystem()
val hostArch = DefaultNativePlatform.getCurrentArchitecture()
val nativeTargetName = when {
    hostOs.isMacOsX && hostArch.isAmd64 -> "macosX64"
    hostOs.isMacOsX && hostArch.isArm64 -> "macosArm64"
    hostOs.isLinux && hostArch.isAmd64 -> "linuxX64"
    hostOs.isLinux && hostArch.isArm64 -> "linuxArm64"
    hostOs.isWindows && hostArch.isAmd64 -> "mingwX64"
    else -> throw GradleException("$hostOs:$hostArch is not supported in Kotlin/Native.")
}

kotlin {
    jvmToolchain(21)

    jvm()
    js {
        nodejs()
        binaries.executable()
    }
    when (nativeTargetName) {
        "macosX64" -> macosX64()
        "macosArm64" -> macosArm64()
        "linuxX64" -> linuxX64()
        "linuxArm64" -> linuxArm64()
        "mingwX64" -> mingwX64()
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation("org.jetbrains.kotlinx:kotlinx-benchmark-runtime:0.5.0")
            }
        }
    }
}

benchmark {
    targets {
        register("jvm")
        register("js")
        register(nativeTargetName)
    }
}
