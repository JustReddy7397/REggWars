import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
    id("com.gradleup.shadow") version "9.6.1"
    kotlin("jvm") version "2.3.21"
}

group = "dev.joepdulk.whaleggwars"

fun gitBranch(): String {
    val process = ProcessBuilder("git", "rev-parse", "--abbrev-ref", "HEAD")
        .redirectErrorStream(true)
        .start()

    val output = process.inputStream.bufferedReader().readText().trim()

    val exitCode = process.waitFor()

    if (exitCode != 0) {
        throw RuntimeException("Failed to get git branch name $output. Exit code: $exitCode")
    }

    return output;
}

fun branch() = gitBranch()

version = "${branch()}-1.0.0"

val targetJavaVersion = 25

allprojects {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension>("java") {
            val javaVersion = JavaVersion.toVersion(targetJavaVersion)
            sourceCompatibility = javaVersion
            targetCompatibility = javaVersion

            if (JavaVersion.current() < javaVersion) {
                toolchain.languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))
            }
        }
    }
}

repositories {
    gradlePluginPortal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    paperweight.paperDevBundle("26.3.build.+")
}

subprojects {
    apply {
        plugin("java")
        plugin("com.gradleup.shadow")
        plugin("org.jetbrains.kotlin.jvm")
        plugin("io.papermc.paperweight.userdev")
    }

    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    tasks.withType<ShadowJar>().configureEach {
        mergeServiceFiles()
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        archiveClassifier.set("")
        archiveVersion.set("")
        minimize()
        destinationDirectory.set(rootProject.layout.buildDirectory)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        if (targetJavaVersion >= 10 || JavaVersion.current().isJava10Compatible) {
            options.release.set(targetJavaVersion)
        }
    }

}

kotlin {
    jvmToolchain(25)
}


