plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val releaseStoreFile = System.getenv("ANDROID_KEYSTORE_PATH")
    ?.takeIf { it.isNotBlank() }
    ?.let { file(it) }
    ?.takeIf { it.exists() }
val ciVersionCode = System.getenv("APP_VERSION_CODE")?.toIntOrNull()
val ciVersionName = System.getenv("APP_VERSION_NAME")?.takeIf { it.isNotBlank() }

android {
    namespace = "com.bechma.aprendiendoruso"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.bechma.aprendiendoruso"
        minSdk = 26
        targetSdk = 37
        versionCode = ciVersionCode ?: 2
        versionName = ciVersionName ?: "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    flavorDimensions += "env"
    productFlavors {
        create("prod") {
            dimension = "env"
        }
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseStoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

fun registerGrantDebugSecureSettings(flavorName: String, appId: String) {
    val capFlavor = flavorName.replaceFirstChar { it.uppercaseChar() }
    val grantTask = tasks.register("grant${capFlavor}DebugSecureSettings") {
        dependsOn("install${capFlavor}Debug")
        val adbFileProvider = androidComponents.sdkComponents.adb
        doLast {
            val adb = adbFileProvider.get().asFile.absolutePath
            val devicesProc = ProcessBuilder(adb, "devices").redirectErrorStream(true).start()
            val devicesOut = devicesProc.inputStream.bufferedReader().readText()
            devicesProc.waitFor()

            val serials = devicesOut.lineSequence()
                .drop(1)
                .map { it.trim() }
                .filter { it.endsWith("\tdevice") || it.contains(" device") }
                .map { it.split(Regex("\\s+")).first() }
                .toList()

            val permissionsToGrant = listOf(
                "android.permission.WRITE_SECURE_SETTINGS",
                "android.permission.RECORD_AUDIO"
            )
            for (serial in serials) {
                for (permission in permissionsToGrant) {
                    val proc = ProcessBuilder(
                        adb, "-s", serial, "shell", "pm", "grant",
                        appId,
                        permission
                    ).redirectErrorStream(true).start()
                    proc.inputStream.bufferedReader().readText()
                    proc.waitFor()
                }
            }
        }
    }

    tasks.matching { it.name == "connected${capFlavor}DebugAndroidTest" }.configureEach {
        dependsOn(grantTask)
    }
}

registerGrantDebugSecureSettings("prod", "com.bechma.aprendiendoruso")
registerGrantDebugSecureSettings("dev", "com.bechma.aprendiendoruso.dev")
