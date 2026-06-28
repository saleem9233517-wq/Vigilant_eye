////plugins {
////    alias(libs.plugins.android.application)
////    alias(libs.plugins.kotlin.android)
////    alias(libs.plugins.kotlin.kapt)
////}
////
////android {
////    namespace = "com.example.fyp"
////    compileSdk = 35
////
////    defaultConfig {
////        applicationId = "com.example.fyp"
////        minSdk = 23
////        targetSdk = 35
////        versionCode = 1
////        versionName = "1.0"
////
////        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
////    }
////
////    buildTypes {
////        release {
////            isMinifyEnabled = false
////            proguardFiles(
////                getDefaultProguardFile("proguard-android-optimize.txt"),
////                "proguard-rules.pro"
////            )
////        }
////    }
////
////    compileOptions {
////        sourceCompatibility = JavaVersion.VERSION_1_8
////        targetCompatibility = JavaVersion.VERSION_1_8
////    }
////
////    kotlinOptions {
////        jvmTarget = "1.8"
////    }
////
////    buildFeatures {
////        viewBinding = true
////    }
////}
////
////dependencies {
////
////
////    implementation("com.google.android.exoplayer:exoplayer:2.19.1")
////    // Core
////    implementation(libs.androidx.core.ktx)
////    implementation(libs.androidx.appcompat)
////    implementation(libs.material)
////    implementation(libs.androidx.constraintlayout)
////
////    // RecyclerView
////    implementation("androidx.recyclerview:recyclerview:1.3.2")
////
////    // CardView
////    implementation("androidx.cardview:cardview:1.0.0")
////
////    // Swipe Refresh
////    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
////
////    // Lifecycle
////    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
////    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
////
////    // Coroutines
////    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
////
////    // Retrofit
////    implementation("com.squareup.retrofit2:retrofit:2.9.0")
////    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
////
////    // OkHttp
////    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
////
////
////        implementation("androidx.media3:media3-exoplayer:1.3.1")
////        implementation("androidx.media3:media3-ui:1.3.1")
////
////
////    // Image loading
////    implementation("com.squareup.picasso:picasso:2.8")
////    implementation("com.github.bumptech.glide:glide:4.16.0")
////    implementation(libs.ui.test)
////    implementation(libs.androidx.activity)
////    implementation(libs.androidx.compose.ui.ui.test)
////    implementation(libs.androidx.media3.ui)
////    kapt("com.github.bumptech.glide:compiler:4.16.0")
////
////    // Volley
////    implementation(libs.volley)
////
////    // Testing
////    testImplementation(libs.junit)
////    androidTestImplementation(libs.androidx.junit)
////    androidTestImplementation(libs.androidx.espresso.core)
////}
//
//plugins {
//    id("com.android.application")
//    id("org.jetbrains.kotlin.android")
//}
//
//android {
//    namespace = "com.example.fyp"
//    compileSdk = 35
//
//    defaultConfig {
//        applicationId = "com.example.fyp"
//        minSdk = 23
//        targetSdk = 35
//        versionCode = 1
//        versionName = "1.0"
//
//        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
//    }
//
//    buildFeatures {
//        viewBinding = true
//    }
//
//    compileOptions {
//        sourceCompatibility = JavaVersion.VERSION_17
//        targetCompatibility = JavaVersion.VERSION_17
//    }
//
//    kotlinOptions {
//        jvmTarget = "17"
//    }
//}
//
//dependencies {
//    // AndroidX core
//    implementation("androidx.core:core-ktx:1.13.1")
//    implementation("androidx.activity:activity-ktx:1.9.3")
//    implementation("androidx.appcompat:appcompat:1.7.0")
//
//    // Material UI
//    implementation("com.google.android.material:material:1.12.0")
//
//    // Layouts
//    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
//    implementation("androidx.recyclerview:recyclerview:1.3.2")
//    implementation("androidx.cardview:cardview:1.0.0")
//
//    // Retrofit / API
//    implementation("com.squareup.retrofit2:retrofit:2.11.0")
//    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
//
//    // OkHttp
//    implementation("com.squareup.okhttp3:okhttp:4.12.0")
//    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
//
//    // Image loading
//    implementation("com.squareup.picasso:picasso:2.8")
//    implementation("com.github.bumptech.glide:glide:4.16.0")
//
//    // ExoPlayer / Media3
//    // DO NOT use 1.10.1 because it requires compileSdk 36.
//    // This version works with compileSdk 35.
//    implementation("androidx.media3:media3-exoplayer:1.3.1")
//    implementation("androidx.media3:media3-ui:1.3.1")
//
//    // Testing
//    testImplementation("junit:junit:4.13.2")
//    androidTestImplementation("androidx.test.ext:junit:1.1.5")
//    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
//}

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.fyp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.fyp"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // IMPORTANT FIX (HTTP APIs like Flask)
        buildConfigField("boolean", "ALLOW_HTTP", "true")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {

    // ================= CORE =================
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("com.google.android.material:material:1.12.0")

    // ================= UI =================
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // ================= NETWORK =================
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Volley (YOU ARE USING IT)
    implementation("com.android.volley:volley:1.2.1")

    // ================= IMAGE =================
    implementation("com.squareup.picasso:picasso:2.8")
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // ================= MEDIA =================
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")
    implementation(libs.androidx.compose.ui.ui.test)
    implementation(libs.androidx.activity)

    // ================= TESTING =================
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}