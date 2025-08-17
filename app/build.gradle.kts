plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("dagger.hilt.android.plugin") // Hilt plugin
    id("org.jetbrains.kotlin.kapt") // Kapt for dependency injection
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.cdruntriton"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.cdruntriton"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("${rootDir}/app/debug.keystore")
            storePassword = "android"
            keyAlias = "AndroidDebugKey"
            keyPassword = "android"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}


dependencies {
    // Core AndroidX Libraries
    implementation (libs.androidx.core.ktx.v1150)
    implementation (libs.androidx.lifecycle.runtime.ktx.v287)
    implementation (libs.androidx.activity.compose.v193)
    implementation (libs.androidx.appcompat)

    // Jetpack Compose
    implementation (platform ("androidx.compose:compose-bom:2024.11.00")) // Última versión estable
    implementation (libs.ui)
    implementation (libs.ui.graphics)
    implementation (libs.ui.tooling.preview)
    implementation (libs.material3)
    implementation (libs.androidx.navigation.compose.v284)
    implementation (libs.androidx.lifecycle.runtime.compose)
    

    // Firebase
    implementation (platform(libs.firebase.bom.v3233)) // Última versión
    implementation (libs.com.google.firebase.firebase.analytics)
    implementation (libs.com.google.firebase.firebase.auth.ktx)
    implementation (libs.google.firebase.firestore.ktx)
    implementation (libs.firebase.storage.ktx)
    implementation (libs.play.services.auth)

    // Material Design y Fuentes
    implementation (libs.androidx.material)
    implementation (libs.androidx.ui.text.google.fonts.v175)

    // DataStore (Preferences)
    implementation("androidx.datastore:datastore-preferences:1.1.2")


    // Librerías útiles
    implementation (libs.accompanist.pager)
    implementation (libs.accompanist.pager.indicators.v0330)
    implementation (libs.coil.compose.v240)

    // SplashScreen API
    implementation (libs.androidx.core.splashscreen)
    implementation(libs.google.places)
    implementation(libs.runtime.livedata)
    implementation(libs.androidx.storage)
    implementation(libs.androidx.compose.material)

    // ConstraintLayout
    implementation(libs.constraint)
    //Glide
    implementation(libs.glide)
    //Navigation
    implementation(libs.navigation.compose)
    implementation(libs.androidx.media3.common.ktx)

    // Test
    testImplementation (libs.junit)
    androidTestImplementation (libs.androidx.junit)
    androidTestImplementation (libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom.v20241100))
    androidTestImplementation (libs.ui.test.junit4)

    // Debug
    debugImplementation (libs.ui.tooling)
    debugImplementation (libs.ui.test.manifest)

    // Hilt
    implementation (libs.hilt.android.v2481)
    kapt (libs.hilt.compiler.v2481)

    // Retrofit
    implementation (libs.retrofit)
    implementation (libs.converter.gson)
    implementation (libs.logging.interceptor)

    // Genrador codigo QR

    implementation (libs.zxing.core)

    // Conexion email
    implementation (libs.android.mail)
    implementation (libs.android.activation)

    // Stripe Android SDK
    implementation("com.stripe:stripe-android:21.4.1")

    implementation("com.googlecode.libphonenumber:libphonenumber:8.13.36")



}



