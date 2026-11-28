import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.3.20"
    application
}

group = "aoc"
version = "0.1.0"

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
    }
}

application {
    mainClass.set("aoc.MainKt")
}

dependencies {
    testImplementation(kotlin("test-junit5"))
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    val temporaryDirectory = layout.buildDirectory.dir("tmp/test").get().asFile
    systemProperty("java.io.tmpdir", temporaryDirectory.absolutePath)
    doFirst { temporaryDirectory.mkdirs() }
    testLogging {
        events("failed", "skipped")
    }
}

tasks.wrapper {
    gradleVersion = "9.1.0"
    distributionUrl = "https://services.gradle.org/distributions/gradle-9.1.0-bin.zip"
    distributionSha256Sum = "a17ddd85a26b6a7f5ddb71ff8b05fc5104c0202c6e64782429790c933686c806"
}
