plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android { namespace = "com.tetros.pixelblocks"; compileSdk = 35
    kotlinOptions { jvmTarget = "1.8" }
    defaultConfig { applicationId = "com.tetros.pixelblocks"; minSdk = 23; targetSdk = 28; versionCode = 1; versionName = "1.0" }
}
