import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
    alias(libs.plugins.google.gms.google.services)
}


val localProperties = Properties().apply {
    val f = rootProject.file("secrets.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun prop(key: String, default: String = ""): String =
    localProperties.getProperty(key) ?: System.getenv(key.uppercase().replace('.', '_')) ?: default

android {
    // ... существующее ...
    defaultConfig {
        // ... существующее ...
        buildConfigField("String", "BASE_URL", "\"${prop("billing.api.base.url")}\"")
        buildConfigField("String", "BASE_PAYMENT_URL", "\"${prop("billing.payment.base.url")}\"")
        buildConfigField("String", "CKASSA_PERSONALIZATION_URL", "\"${prop("billing.ckassa.personalization.url")}\"")
        buildConfigField("String", "PROVIDER_NPO_CODIT", "\"${prop("billing.provider.npo.codit")}\"")
        buildConfigField("String", "PROVIDER_EMNET", "\"${prop("billing.provider.emnet")}\"")
        buildConfigField("String", "PROVIDER_PTK", "\"${prop("billing.provider.ptk")}\"")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

val appId = "com.kvadroks.billing"
val vCode = 1
val vName = "1.006"

android {
    namespace = appId
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }



    defaultConfig {
        applicationId = appId
        minSdk = 26
        targetSdk = 37
        versionCode = vCode
        versionName = vName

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
}

base {
    archivesName.set("Billing_${vName}")
}


dependencies {
    implementation(libs.download.install)
    implementation(project(":chat"))


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.firebase.messaging)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.ktor.client.mock)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)


    //datastore
    implementation(libs.androidx.datastore.preferences)

    //ktor
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.andriod)
    implementation(libs.ktor.serialization.kotlinx.xml)
    implementation(libs.ktor.serialization.kotlinx.json)


    //Koin
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.androidx.workmanager)

    // Coil
    implementation(libs.coil.compose)

    //date-time
    implementation(libs.kotlinx.datetime)

    //navigation
    implementation(libs.androidx.navigation.compose)

    //jsoup
    implementation(libs.jsoup)


    implementation(libs.compose)



}