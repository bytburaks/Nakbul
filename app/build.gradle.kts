plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.bytburak.nakbul"
    compileSdk {
        version = release(37)
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.bytburak.nakbul"
        minSdk = 28
        targetSdk = 37
        versionCode = 5
        versionName = "1.3"

        // Bağımlılıkların kullanılmayan onlarca çevirisini AAB'ye ekleme.
        // Uygulama Türkçe, İngilizce ise Android'in güvenli geri dönüş dilidir.
        resourceConfigurations += listOf("tr", "en")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "STADIA_API_KEY",
            "\"1bf2f7e4-c2ce-42cb-871f-9c1486cd9822\""
        )
    }

    buildTypes {
        release {
            // R8: kullanılmayan kodu/kaynakları kaldırır, kodu optimize edip karartır.
            isMinifyEnabled = true
            isShrinkResources = true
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.cardview)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(platform("com.google.firebase:firebase-bom:34.5.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("androidx.work:work-runtime:2.10.1")
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("com.hbb20:ccp:2.7.0")
    implementation("com.google.android.play:app-update:2.1.0")
}
