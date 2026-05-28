/*
 * Copyright 2025 4DSOFT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.cash.paparazzi)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.crashlytics.gradle)
    alias(libs.plugins.google.dagger.hilt)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.openapi.generator)
    alias(libs.plugins.google.services)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlinx.serialization)
    id("kotlinx-serialization")
}

val repoxNamespace = "android.template"

android {
    namespace = repoxNamespace
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = repoxNamespace
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.compileSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "$repoxNamespace.HiltTestRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Enable room auto-migrations
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }

        buildConfigField(type = "String", name = "DATABASE_NAME", value = "\"RepoxDatabase\"")
    }

    val developmentBaseUrl = "\"baseUrl.development\""
    val testBaseUrl = "\"baseUrl.test\""
    val productionBaseUrl = "\"baseUrl.production\""

    val developmentApiKey = "\"apiKeyDevelopment\""
    val testApiKey = "\"apiKeyTest\""
    val productionApiKey = "\"apiKeyProduction\""

    val developmentKeyCloakIssuer = "\"http://192.168.1.44:8080/auth/realms/master\""
    val testKeyCloakIssuer = "\"https://<YOUR_KEYCLOAK_DOMAIN>/realms/<YOUR_REALM>\""
    val productionKeyCloakIssuer = "\"https://<YOUR_KEYCLOAK_DOMAIN>/realms/<YOUR_REALM>\""

    val developmentKeyCloakClientId = "\"security-admin-console\""
    val testKeyCloakClientId = "\"<KEY_CLOAK_CLIENT_ID>\""
    val productionKeyCloakClientId = "\"<KEY_CLOAK_CLIENT_ID>\""


    flavorDimensions += "version"
    productFlavors {
        create("flavorDevelopment") {
            dimension = "version"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"

            manifestPlaceholders["appAuthRedirectScheme"] = "devapp"

            buildConfigField(type = "String", name = "BASE_URL", value = developmentBaseUrl)
            buildConfigField(type = "String", name = "API_KEY", value = developmentApiKey)
            buildConfigField(type = "String", name = "KEYCLOAK_ISSUER", value = developmentKeyCloakIssuer)
            buildConfigField(type = "String", name = "KEYCLOAK_CLIENT_ID", value = developmentKeyCloakClientId)
        }
        create("flavorTest") {
            dimension = "version"
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"

            manifestPlaceholders["appAuthRedirectScheme"] = "testapp"

            buildConfigField(type = "String", name = "BASE_URL", value = testBaseUrl)
            buildConfigField(type = "String", name = "API_KEY", value = testApiKey)
            buildConfigField(type = "String", name = "KEYCLOAK_ISSUER", value = testKeyCloakIssuer)
            buildConfigField(type = "String", name = "KEYCLOAK_CLIENT_ID", value = testKeyCloakClientId)
        }
        create("flavorProduction") {
            dimension = "version"
            applicationIdSuffix = ".prod"
            versionNameSuffix = "-prod"

            manifestPlaceholders["appAuthRedirectScheme"] = "prodapp"

            buildConfigField(type = "String", name = "BASE_URL", value = productionBaseUrl)
            buildConfigField(type = "String", name = "API_KEY", value = productionApiKey)
            buildConfigField(type = "String", name = "KEYCLOAK_ISSUER", value = productionKeyCloakIssuer)
            buildConfigField(type = "String", name = "KEYCLOAK_CLIENT_ID", value = productionKeyCloakClientId)
        }

    }

    buildTypes {
        debug {
        }
        release {
            isMinifyEnabled = false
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
        buildConfig = true
    }
    packaging {
        resources {
            excludes.addAll(
                listOf(
                    "/META-INF/{AL2.0,LGPL2.1}",
                    "META-INF/LICENSE.md",
                    "META-INF/LICENSE-notice.md",
                    "META-INF/LICENSE",
                    "META-INF/LICENSE.txt",
                    "META-INF/NOTICE",
                    "META-INF/NOTICE.txt"
                )
            )
        }
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // open api generated classes
    sourceSets {
        getByName("main") {
            java.srcDirs("$projectDir/build/src/main/kotlin")
        }
    }
    tasks.named("preBuild") {
        dependsOn(tasks.withType<GenerateTask>())
    }

}

dependencies {

    implementation(platform(libs.compose.bom))
    implementation(platform(libs.firebase.bom))
    implementation(libs.android.material)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.coil.compose)
    implementation(libs.coil.okhttp)
    implementation(libs.compose.material)
    implementation(libs.compose.material.adaptive)
    implementation(libs.compose.material.adaptive.navigation)
    implementation(libs.compose.material.adaptive.navigation.suite)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.datastore.preferences)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.google.gson)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.openid.appauth)
    implementation(libs.square.logging.interceptor)
    implementation(libs.square.retrofit)
    implementation(libs.square.retrofit.converter.gson)
    implementation(libs.square.retrofit.converter.moshi)
    implementation(libs.square.retrofit.converter.scalar)
    implementation(libs.timber)

    debugImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.ui.test.manifest)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.square.leakcanary)

    annotationProcessor(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockito)
    testImplementation(libs.mockK)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.compose.ui.test.junit)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(libs.turbine)
    androidTestImplementation(libs.mockito)
    androidTestImplementation(libs.mockito.android)
    androidTestImplementation(libs.mockK.android)
    androidTestImplementation(libs.square.mock.webserver)

    ksp(libs.androidx.room.compiler)
    ksp(libs.hilt.compiler)

    kspAndroidTest(libs.hilt.android.compiler)

}

tasks.formatKotlinMain {
    exclude { it.file.path.contains("build/")}
}

tasks.lintKotlinMain {
    exclude { it.file.path.contains("build/")}
}

tasks.register("formatAndLintKotlin") {
    dependsOn("formatKotlin", "lintKotlin")
    group = "code quality"
    description = "Applies formatting and runs Kotlin linting"
}


openApiGenerate {
    generatorName.set("kotlin") // Use Kotlin generator
    library.set("jvm-retrofit2") // Use Retrofit2 with OkHttp
    inputSpec.set("$rootDir/app/openapi/openapi.yaml") // Path to OpenAPI spec
    outputDir.set("$projectDir/build") // Output directory for generated code
    ignoreFileOverride.set("$projectDir/openapi-generator-ignore")
    apiPackage.set("$repoxNamespace.core.network")
    packageName.set("$repoxNamespace.data.model") // Package name for generated code

    configOptions.put("useCoroutines", "true") // Enable coroutines for async calls
    configOptions.put("dateLibrary", "java8") // Use Java 8 time library
    configOptions.put("serializationLibrary", "kotlinx_serialization") // Use kotlinx_serialization for JSON parsing
    configOptions.put("enumPropertyNaming", "UPPERCASE") // Format enums in uppercase
    configOptions.put("useRxJava", "false") // Ensure RxJava is not included


    configOptions.put("exceptionHandler", "true")
    configOptions.put("useOneOfDiscriminatorLookup", "true")
}


// Invoke openApiGenerator, configure by your needs
afterEvaluate {
    tasks.findByName("compileDebugKotlin")?.dependsOn("openApiGenerate")
    tasks.findByName("compileReleaseKotlin")?.dependsOn("openApiGenerate")
}
