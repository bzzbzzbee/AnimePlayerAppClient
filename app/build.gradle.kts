plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

android {
    namespace = "com.example.myapplication"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Android Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose & Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Сетевые клиенты
    implementation(libs.okhttp)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.content.negotiation)
    implementation("io.ktor:ktor-client-okhttp:3.0.0")
    implementation("io.ktor:ktor-client-auth:3.0.0")

    // Парсинг JSON и Сериализация
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.0.0")
    implementation(libs.kotlinx.serialization.json)

    // HTML Парсинг (Scraping)
    implementation(libs.jsoup)

    // Навигация и Жизненный цикл экранов
    implementation(libs.decompose)
    implementation(libs.decompose.compose)
    implementation(libs.lifecycle.coroutines)

    // Внедрение зависимостей (Dependency Injection)
    implementation(libs.koin.core)
    implementation(libs.koin.android)

    // Фоновые потоки и Асинхронность
    implementation(libs.kotlinx.coroutines.core)

    //ExoPplayer
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.ui.compose.material3)

    // Загрузка и кэширование постеров из сети (Coil 3)
    implementation(libs.coil.compose)
    implementation("io.coil-kt.coil3:coil-network-ktor3:3.0.4")

    //БД  Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.compose.runtime)
    ksp("androidx.room:room-compiler:2.7.0-alpha07")

    // Локальные Unit-тесты
    testImplementation(libs.junit)

    // Инструментальные UI-тесты (внутри Android)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Инструменты отладки и инспекции Layout
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}