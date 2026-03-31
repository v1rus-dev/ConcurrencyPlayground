plugins {
    application
    kotlin("jvm") version "2.0.21"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":core-java"))
    implementation(project(":core-kotlin"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
}

application {
    mainClass.set("dev.playground.ui.MainKt")
}
