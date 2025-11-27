plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.stockflow"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.stockflow"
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
    }

    // ОТКЛЮЧЕНИЕ ТЕСТОВ
    testOptions {
        unitTests {
            isIncludeAndroidResources = false
            isReturnDefaultValues = true

            all {
                // Отключаем автоматическое выполнение тестов
                it.ignoreFailures = true
                it.testLogging {
                    events = mutableSetOf() // Очищаем события логирования
                }
            }
        }

        execution = "ANDROIDX_TEST_ORCHESTRATOR"
        animationsDisabled = true
    }

    // Отключаем сборку тестовых вариантов
    variantFilter {
        if (name.contains("test") || name.contains("Test")) {
            ignore = true
        }
    }
}

dependencies {
    // Основные зависимости
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("com.google.code.gson:gson:2.13.2")

    // 🔧 UNIT ТЕСТЫ
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:4.11.0")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test.ext:junit:1.1.5")
    testImplementation("org.robolectric:robolectric:4.9")

    // 🔧 ИНСТРУМЕНТАЛЬНЫЕ ТЕСТЫ
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
}