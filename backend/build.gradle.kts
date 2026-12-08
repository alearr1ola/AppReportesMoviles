import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Mismo Kotlin que la app
    kotlin("jvm") version "2.4.10"
    application
}

dependencies {
    // Gson: la misma version que ya usa la app a traves de converter-gson
    implementation("com.google.code.gson:gson:2.13.1")
    // Driver JDBC oficial de Oracle (aprobado)
    implementation("com.oracle.database.jdbc:ojdbc11:23.26.4.0.0")
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
}
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

application {
    mainClass.set("MainKt")
}
