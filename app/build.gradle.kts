import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.google.services)
}

// La keystore de lanzamiento se guarda fuera del repositorio (local.properties o variables de entorno).
val propiedadesFirma = Properties()
val archivoPropiedadesFirma = rootProject.file("local.properties")
if (archivoPropiedadesFirma.exists()) {
    archivoPropiedadesFirma.inputStream().use { propiedadesFirma.load(it) }
}
fun propiedadFirma(nombre: String, variable: String): String? =
    propiedadesFirma.getProperty(nombre) ?: System.getenv(variable)
val rutaKeystore = propiedadFirma("signing.storeFile", "MICUENTAS_STORE_FILE")

android {
    namespace = "com.marlo.micuentas"
    compileSdk = 36

    signingConfigs {
        create("release") {
            if (rutaKeystore != null) {
                storeFile = rootProject.file(rutaKeystore)
                storePassword = propiedadFirma("signing.storePassword", "MICUENTAS_STORE_PASSWORD")
                keyAlias = propiedadFirma("signing.keyAlias", "MICUENTAS_KEY_ALIAS")
                keyPassword = propiedadFirma("signing.keyPassword", "MICUENTAS_KEY_PASSWORD")
            }
        }
    }

    defaultConfig {
        applicationId = "com.marlo.micuentas"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (rutaKeystore != null) {
                signingConfig = signingConfigs.getByName("release")
            }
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
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.appcheck)
    releaseImplementation(libs.firebase.appcheck.playintegrity)
    debugImplementation(libs.firebase.appcheck.debug)
    implementation(libs.play.services.auth)
    implementation(libs.kotlinx.coroutines.play.services)
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.ui.test)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
