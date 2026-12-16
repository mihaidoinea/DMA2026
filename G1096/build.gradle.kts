plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ro.ase.ie.g1096"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ro.ase.ie.g1096"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { viewBinding = true}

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
// in this folder, next to this file). Without the file the plugin is not applied: the app still
// builds and runs, using only the JSON download.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.google.firebase.database)
    implementation(libs.material)
    implementation(libs.glide)
    implementation(libs.swiperefreshlayout)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}