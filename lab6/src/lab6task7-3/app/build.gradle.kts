plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // ⚠️ Используем совместимую версию плагина
    id("com.google.protobuf") version "0.9.6"
}

android {
    namespace = "com.shvarsman.guessthenumber"

    // ✅ Исправлено: правильный синтаксис compileSdk
    compileSdk = 36

    defaultConfig {
        applicationId = "com.shvarsman.guessthenumber"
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
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    // ✅ ВАЖНО: Настройка sourceSets для protobuf файлов
    sourceSets {
        getByName("main") {
            proto {
                srcDir("src/main/proto")
            }
            java {
                srcDirs("build/generated/source/proto/main/kotlin")
            }
        }
    }
}

dependencies {
    // Compose и базовые зависимости
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Тесты
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // ✅ DataStore Proto зависимости
    implementation("androidx.datastore:datastore-proto:1.0.0")
    implementation("com.google.protobuf:protobuf-kotlin-lite:3.25.2")
}

// ✅ Конфигурация protobuf - совместимая с AGP 8.x
protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.2"
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("kotlin") {
                    option("lite")
                }
            }
            // ✅ Для Android: добавляем Java генерацию с lite runtime
            task.plugins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}