// DeviceLocker/build.gradle.kts (Project level)
buildscript {
    dependencies {
        classpath("com.android.tools.build:gradle:8.11.2")
        classpath("com.google.gms:google-services:4.4.0")
    }
}
plugins {
    id("com.android.application") version "8.11.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.10" apply false
}