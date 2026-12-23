plugins { id("com.android.application") version "9.4.1" }

android {
    namespace = "tr.sorupusulasi"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "tr.sorupusulasi"
        minSdk = 28
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}


