// ============== MAIN CONFIG ==============
group = "progmeth_2026_1"
version = "1"
// =========================================

application {
    // Ex. "src/main/java/game/DeckManager.java" becomes "game.Deckmanager"
    mainClass.set("duckkitchen.Launcher")
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // JavaFX for both computers, so one jar runs on Windows and on an Apple silicon Mac
    for (platform in listOf("win", "mac-aarch64")) {
        for (module in listOf("base", "graphics", "media")) {
            runtimeOnly("org.openjfx:javafx-$module:25.0.4:$platform")
        }
    }

    // JUnit dependencies
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

javafx {
    version = "25.0.4"
    modules = listOf("javafx.graphics", "javafx.media")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()

    // this is to force the "test" task to run all tests every time
    // regardless of whether there's any changes,
    // comment out this line if you prefer it otherwise
    outputs.upToDateWhen { false }
}

// Gradle "jar" -> build/libs/DuckKitchen-1-with-sources.jar
// Runs by itself (java -jar), and holds the game code, the JUnit tests and the pictures/text.
tasks.jar {
    // Set duplicate handling strategy
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // Include compiled classes (default behavior)
    from(sourceSets.main.get().output)

    // JavaFX of this computer, so the jar opens with a double click
    from({ configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) } })
    exclude("module-info.class", "META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA")

    // Include source code: the game and its JUnit tests
    from(sourceSets.main.get().allSource)
    from(sourceSets.test.get().allSource) { into("test") }

    // and the rest of the project, so the jar holds everything needed to build it again
    from(layout.projectDirectory) {
        include("build.gradle.kts", "settings.gradle.kts", "gradlew", "gradlew.bat",
            "gradle/**", "README.md", "docs/**")
        into("project")
    }

    // Make it executable by setting the main class
    manifest {
        attributes("Main-Class" to application.mainClass.get(), "Enable-Native-Access" to "ALL-UNNAMED")
    }

    archiveFileName = "${project.name}-${project.version}-with-sources.jar"
}
