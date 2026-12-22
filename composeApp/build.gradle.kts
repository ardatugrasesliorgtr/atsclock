import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.androidApplication)
}

val appVersion = "1.0.0"

kotlin {
    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    jvm("desktop") {
        // Debian 12 ve Ubuntu 22.04'teki Java 17'de de çalışsın.
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.coroutines.core)
            implementation(libs.serialization.json)
            implementation(libs.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core)
            implementation(libs.androidx.exif)
        }
        val desktopMain by getting {
            dependencies {
                // Varsayılan: derlenen işletim sisteminin yerel grafik kitaplığı (Skiko).
                // Linux'ta Windows zip'i için: -Psaat.target=windows (bkz. packaging/windows-zip.sh)
                // -Psaat.target=linux-all: amd64 + arm64 birlikte (ats-clock_all.deb, bkz. packaging/linux-deb.sh)
                when (project.findProperty("saat.target")) {
                    "windows" -> implementation(compose.desktop.windows_x64)
                    "linux" -> implementation(compose.desktop.linux_x64)
                    "linux-all" -> {
                        implementation(compose.desktop.linux_x64)
                        implementation(compose.desktop.linux_arm64)
                    }
                    else -> implementation(compose.desktop.currentOs)
                }
                implementation(libs.coroutines.swing)
            }
        }
    }
}

android {
    namespace = "org.ats.clock"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.ats.clock"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 11
        versionName = appVersion
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // kotlinx-datetime, Android 8.0 altında java.time için buna ihtiyaç duyar.
        isCoreLibraryDesugaringEnabled = true
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
    // F-Droid / tekrarlanabilir derleme için bağımlılık meta verisini APK'ya gömme.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar)
}

compose.desktop {
    application {
        mainClass = "org.ats.clock.MainKt"
        nativeDistributions {
            // Msi/Exe yalnızca Windows'ta, Deb/Rpm yalnızca Linux'ta üretilebilir (jpackage çapraz derlemez).
            targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.AppImage, TargetFormat.Msi, TargetFormat.Exe)
            packageName = "ats-clock"
            packageVersion = appVersion
            description = "Açık kaynak, çevrim dışı saat uygulaması"
            vendor = "Arda Tuğra SESLİ"
            licenseFile.set(rootProject.file("LICENSE"))
            // Ses için java.desktop yeterli; jlink'in eksik modül bırakmaması için açıkça yazıldı.
            modules("java.desktop", "java.naming", "jdk.unsupported")
            linux {
                menuGroup = "Utility"
                iconFile.set(rootProject.file("packaging/saat.png"))
                debMaintainer = "ardatugrasesli@proton.me"
                appCategory = "Utility"
            }
            windows {
                iconFile.set(rootProject.file("packaging/saat.ico"))
                menuGroup = "Saat"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                // Sürüm yükseltmede eski kurulumun üzerine yazılsın diye sabit kalmalı.
                upgradeUuid = "6f0b7f3e-6c1e-4d8a-9b54-2a1f3c7e9d10"
            }
        }
    }
}
