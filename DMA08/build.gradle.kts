plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ro.ase.ie.dma08"
    compileSdk {
        version = release(37)
    }

    buildFeatures { viewBinding = true}

    defaultConfig {
        applicationId = "ro.ase.ie.dma08"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { buildConfig = true }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

// Firebase is configured by google-services.json (download it from the Firebase console and put it
// in this folder). Without the file the plugin is not applied: the app still builds and runs,
// using only Retrofit + Room.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}