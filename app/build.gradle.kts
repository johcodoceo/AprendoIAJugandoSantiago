import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("jacoco")

}

val firmaPrivada = Properties()
val archivoFirma = rootProject.file("keystore.properties")
if (archivoFirma.exists()) archivoFirma.inputStream().use { firmaPrivada.load(it) }

android {
    signingConfigs {
        if (firmaPrivada.isNotEmpty()) {
            create("academica") {
                storeFile = rootProject.file(requireNotNull(firmaPrivada.getProperty("storeFile")))
                storePassword = firmaPrivada.getProperty("storePassword")
                keyAlias = firmaPrivada.getProperty("keyAlias")
                keyPassword = firmaPrivada.getProperty("keyPassword")
            }
        }
    }
    namespace = "cl.triskeledu.aprendoia"
    compileSdk = 35

    defaultConfig {
        applicationId = "cl.triskeledu.aprendoia"
        minSdk = 26
        targetSdk = 35
        versionCode = 20
        versionName = "1.15-ep4-retos-online"
        buildConfigField("String", "RETOS_BASE_URL", "\"${providers.gradleProperty("aprendoApiBaseUrl").orElse("http://10.0.2.2:8080/").get()}\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }
        release {
            // La firma release se configura en Android Studio (Build > Generate Signed Bundle / APK).
            // Nunca versionar contraseñas o una clave privada de distribución en GitHub.
            if (firmaPrivada.isNotEmpty()) signingConfig = signingConfigs.getByName("academica")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    implementation("org.osmdroid:osmdroid-android:6.1.20")
    // Fotografías locales proporcionadas por el usuario en res/drawable-nodpi; no requieren red ni Coil.
    // Ubicación actual fiable en teléfonos con servicios Google; fallback Android sin ellos.
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Cámara y lector QR nativo. Modelo ML Kit incluido (sin descarga en primer escaneo).
    val cameraXVersion = "1.4.2"
    implementation("androidx.camera:camera-core:$cameraXVersion")
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("com.google.mlkit:face-detection:16.1.7")
    // Generación offline de imágenes QR para el catálogo académico.
    implementation("com.google.zxing:core:3.5.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Reproductor YouTube IFrame embebido: versión compatible con el stack de la Etapa 3.
    // Permite escuchar eventos de reproducción/fin y conservar controles oficiales.
    implementation("com.pierfrancescosoffritti.androidyoutubeplayer:core:12.1.2")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // APIs externas y microservicio propio: dos instancias de Retrofit.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303") // JSONObject real en pruebas JVM


}

tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>(
    "informeLogicaCombinada"
) {
    dependsOn(
        "createDebugUnitTestCoverageReport",
        "createDebugAndroidTestCoverageReport"
    )

    // Incluimos las tres áreas de lógica evaluadas.
    // No excluimos métodos de negocio sin probar.
    val paquetes = listOf(
        "cl/triskeledu/aprendoia/domain/**",
        "cl/triskeledu/aprendoia/data/repository/**",
        "cl/triskeledu/aprendoia/ui/viewmodel/**"
    )

    classDirectories.setFrom(
        files(
            fileTree(
                layout.buildDirectory.dir(
                    "tmp/kotlin-classes/debug"
                ).get().asFile
            ) {
                include(paquetes)
            },
            fileTree(
                layout.buildDirectory.dir(
                    "intermediates/javac/debug/" +
                            "compileDebugJavaWithJavac/classes"
                ).get().asFile
            ) {
                include(paquetes)
            }
        )
    )

    sourceDirectories.setFrom(
        files("src/main/java", "src/main/kotlin")
    )

    // Archivos de cobertura JVM e instrumentada.
    executionData.setFrom(
        fileTree(layout.buildDirectory.get().asFile) {
            include(
                "outputs/unit_test_code_coverage/" +
                        "debugUnitTest/**/*.exec"
            )
            include("jacoco/testDebugUnitTest.exec")
            include(
                "outputs/code_coverage/" +
                        "debugAndroidTest/connected/**/*.ec"
            )
        }
    )

    doFirst {
        val datos = executionData.files
            .filter { it.exists() && it.length() > 0L }

        check(datos.any { it.extension == "exec" }) {
            "No se encontró cobertura JVM (.exec)."
        }

        check(datos.any { it.extension == "ec" }) {
            "No se encontró cobertura instrumentada (.ec)."
        }

        println("Archivos de cobertura utilizados:")
        datos.forEach { println(it.absolutePath) }

        check(classDirectories.files.isNotEmpty()) {
            "No se encontraron clases de lógica compiladas."
        }
    }

    reports {
        html.required.set(true)
        xml.required.set(true)

        html.outputLocation.set(
            layout.buildDirectory.dir(
                "reports/jacoco/logicaCombinada/html"
            )
        )
        xml.outputLocation.set(
            layout.buildDirectory.file(
                "reports/jacoco/logicaCombinada/report.xml"
            )
        )
    }
}
