import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm")
}

kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_25)
java.targetCompatibility = JavaVersion.VERSION_25
tasks.withType<JavaCompile>().configureEach { options.release.set(25) }

val embeddedProfile by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    implementation(project(":chat-profile"))
    embeddedProfile(project(path = ":chat-profile", configuration = "runtimeElements"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.272-stable")
    implementation("com.github.shynixn.mccoroutine:mccoroutine-bukkit-api:2.23.0")
    runtimeOnly("com.github.shynixn.mccoroutine:mccoroutine-bukkit-core:2.23.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}

// Paper downloads third-party libraries from plugin.yml. Ship our local profile module in the plugin jar.
tasks.jar {
    dependsOn(embeddedProfile)
    from({ embeddedProfile.map { zipTree(it) } }) {
        exclude("META-INF/MANIFEST.MF")
    }
    archiveFileName.set("ChatProfileLab.jar")
}
