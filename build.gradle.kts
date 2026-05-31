plugins {
    // Підключаємо підтримку Java
    java
    // Підключаємо плагін JetBrains Compose для створення графічного інтерфейсу
    id("org.jetbrains.compose") version "1.6.1"
    // Плагін для Kotlin (потрібен для запуску візуальних компонентів Compose)
    kotlin("jvm") version "1.9.23"
}

group = "weatherapp"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    // Бібліотека Gson для розбору JSON, яка вимагається методичкою
    implementation("com.google.code.gson:gson:2.10.1")

    // Клієнт Ktor та двигун CIO для мережевих запитів
    implementation("io.ktor:ktor-client-core:2.3.2")
    implementation("io.ktor:ktor-client-cio:2.3.2")

    // Пакет JetBrains Compose для Desktop додатків
    implementation(compose.desktop.currentOs)
}

// Налаштування для коректної сумісності Java та Kotlin у проєкті
kotlin {
    jvmToolchain(21) // Якщо у тебе Java 21, можна змінити на 21
}