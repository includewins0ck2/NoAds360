import java.util.Properties

plugins {
    id("com.android.application")
}

// 发布签名：keystore.properties 存在时启用（该文件与 keystore/ 目录都不要提交到公开仓库）
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}

android {
    namespace = "com.db.noads360"

    compileSdk { version = release(37) { minorApiLevel = 0 } }

    defaultConfig {
        // 发布到 LSPosed 仓库时需为 io.github.<用户名>.noads360
        // 用 -PmoduleAppId=... 或 gradle.properties 覆盖；默认沿用本地开发包名
        applicationId = (project.findProperty("moduleAppId") as String?) ?: "com.db.noads360"
        minSdk = 26
        targetSdk = 36
        versionCode = ((project.findProperty("moduleVersionCode") as String?) ?: "1").toInt()
        versionName = (project.findProperty("moduleVersionName") as String?) ?: "1.0"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Xposed API：仅编译期使用，运行时由框架提供
    compileOnly("de.robv.android.xposed:api:82")
}
