import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// Chave da TheMealDB lida do secrets.properties, na raiz do projeto (está no .gitignore, nunca vai para o git).
// Sem o arquivo, usa a chave pública de testes "1" que a própria TheMealDB divulga, então o projeto compila sem configuração.
val segredos = Properties().apply {
    val arquivo = rootProject.file("secrets.properties")
    if (arquivo.exists()) arquivo.inputStream().use { load(it) }
}
val chaveMealDb: String = segredos.getProperty("MEALDB_API_KEY")?.trim()?.takeIf { it.isNotEmpty() } ?: "1"

android {
    namespace = "br.com.cadernodereceitas"
    compileSdk = 37

    defaultConfig {
        applicationId = "br.com.cadernodereceitas"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"

        buildConfigField("String", "MEALDB_API_KEY", "\"$chaveMealDb\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
