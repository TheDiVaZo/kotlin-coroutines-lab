import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
java.targetCompatibility = JavaVersion.VERSION_21
tasks.withType<JavaCompile>().configureEach { options.release.set(21) }

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-cbor:1.9.0")
    implementation("com.charleskorn.kaml:kaml:0.104.0")
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}
