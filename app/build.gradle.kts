plugins { id("com.android.application") }

android {
    namespace = "io.github.zilinhero.zilinvchat"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.zilinhero.zilinvchat"
        minSdk = 29
        targetSdk = 35
        versionCode = 151
        versionName = "4.3.2"
    }

    buildTypes {
        release { isMinifyEnabled = false }
        debug { isMinifyEnabled = false }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging { resources { merges += "META-INF/xposed/*" } }
}

// Resolve only the pinned upstream JAR; package the pure Java SILK core, not its desktop media stack.
val silkUpstream by configurations.creating { isTransitive = false }
val silkCoreJar by tasks.registering(Jar::class) {
    archiveFileName.set("zilin-silk-core.jar")
    destinationDirectory.set(layout.buildDirectory.dir("generated/silk"))
    inputs.files(silkUpstream)
    from({ zipTree(silkUpstream.singleFile) }) {
        include("org/jitsi/impl/neomedia/codec/audio/silk/**")
        exclude("**/JavaEncoder*.class", "**/JavaDecoder*.class")
        // Local replacements of two encoder-only numerical routines, not duplicate classes.
        exclude("org/jitsi/impl/neomedia/codec/audio/silk/CorrMatrixFLP.class",
                "org/jitsi/impl/neomedia/codec/audio/silk/ResidualEnergyFLP.class")
        include("META-INF/LICENSE*", "META-INF/NOTICE*")
        eachFile { if (path.startsWith("META-INF/")) path = "META-INF/zilinvchat-silk/" + name }
    }
}

dependencies {
    add(silkUpstream.name, "org.jitsi:libjitsi:1.1-50-g6c95bf22")
    implementation(files(silkCoreJar.flatMap { it.archiveFile }).builtBy(silkCoreJar))
    compileOnly("io.github.libxposed:api:102.0.0")
    implementation("io.github.libxposed:service:102.0.0")
}
