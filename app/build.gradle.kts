import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import com.toolkit.plugs.AppEnvironmentParameters
import com.toolkit.plugs.setupSigningConfigs

plugins {
    alias(libs.plugins.toolkit.application)
    alias(libs.plugins.toolkit.di.hilt)
    alias(libs.plugins.toolkit.room)
    alias(libs.plugins.toolkit.network)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.gms)
    alias(libs.plugins.toolkit.firebase)
    alias(libs.plugins.toolkit.supabase)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.google.firebase.appdistribution)
}

android {
    namespace = "com.vald3nir.controleveicular"
    val parameters = AppEnvironmentParameters.from(envFilePath = "/home/vald3nir/Documentos/GitHub/environments/app-controle-veicular/param.env")
    defaultConfig {
        applicationId = namespace
        versionCode = 1
        versionName = "2026.1.0"
        buildConfigField("String", "APP_PRIVACY_POLICY_URL", parameters.appPrivacyPolicyURL)
        buildConfigField("String", "APP_TERMS_USE_URL", parameters.termsUseURL)
        buildConfigField("String", "WEB_GOOGLE_CLIENT_ID", parameters.webGoogleClientID)
        buildConfigField("int", "DB_VERSION", versionCode.toString()) // todo valdenir remover
        buildConfigField("String", "SUPABASE_URL", parameters.supabaseUrl)
        buildConfigField("String", "SUPABASE_KEY", parameters.supabaseKey)
    }
    setupSigningConfigs(parameters = parameters)
    buildTypes.configureEach {
        extensions.configure<CrashlyticsExtension> {
            mappingFileUploadEnabled = false
        }
    }
}

dependencies {
    implementation(project(":toolkit:core"))
    implementation(project(":toolkit:libs:auth"))
}

baselineProfile {
    automaticGenerationDuringBuild = false
    dexLayoutOptimization = true
}