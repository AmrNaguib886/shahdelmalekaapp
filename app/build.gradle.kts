
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")

}

android {
    namespace = "com.shahdelmaleka.app"
    compileSdk = 35

    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localProperties.load(localPropertiesFile.inputStream())
    }

    defaultConfig {
        applicationId = "com.shahdelmaleka.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField ("String", "DB_HOST", localProperties.getProperty("db.host"))
        buildConfigField ("int", "DB_PORT", localProperties.getProperty("db.port"))
        buildConfigField ("String", "DB_NAME", localProperties.getProperty("db.name"))
        buildConfigField ("String", "DB_USER", localProperties.getProperty("db.user"))
        buildConfigField ("String", "DB_PASS", localProperties.getProperty("db.password"))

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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.media3.common.ktx)
    implementation(libs.firebase.crashlytics.buildtools)
    implementation(libs.cronet.embedded)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(platform(libs.firebase.bom))
    implementation (libs.firebase.auth)
    implementation (libs.firebase.core)
    implementation (libs.firebase.firestore)

        implementation (libs.material.v190) ;// For TabLayout
        implementation ("androidx.viewpager2:viewpager2:1.1.0") // For ViewPager2
        implementation ("com.github.bumptech.glide:glide:4.12.0") // For image loading
        implementation ("com.google.firebase:firebase-firestore-ktx:25.1.4")
    implementation (libs.androidx.appcompat.v161)
    implementation (libs.material.v1120)
    implementation ("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation ("com.google.firebase:firebase-auth-ktx:23.2.0")
    implementation ("com.google.firebase:firebase-firestore-ktx:25.1.4")
    implementation (libs.material.v1120)
    //implementation ("com.microsoft.sqlserver:mssql-jdbc:12.8.1.jre11")
    implementation ("net.sourceforge.jtds:jtds:1.3.1")
        implementation ("com.google.code.gson:gson:2.10.1")


}