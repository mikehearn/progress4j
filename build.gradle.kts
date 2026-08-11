
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.parameters.VisibilityModifier

plugins {
    // Need the kotlin plugin for Dokka to work.
    kotlin("jvm") version "2.4.10"

    // Dokka for documentation site generation.
    id("org.jetbrains.dokka")
}

group = "dev.progress4j"

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

repositories {
    mavenCentral()
}

dokka {
    moduleName.set("progress4j")
    dokkaPublications.html {
        outputDirectory.set(layout.buildDirectory.dir("dokka/htmlMultiModule"))
    }
}
dependencies {
    subprojects.forEach { add("dokka", project(it.path)) }
}
tasks.register("dokkaHtmlMultiModule") {
    group = "documentation"
    dependsOn("dokkaGeneratePublicationHtml")
}

// Generate Javadoc for API module
project(":progress4j-api") {
    tasks.register<Javadoc>("generateApiJavadoc") {
        source = sourceSets["main"].allJava
        classpath = sourceSets["main"].compileClasspath
        setDestinationDir(file("${rootProject.projectDir}/docs/docs/javadoc"))
    }
}

// Task to copy Dokka output to docs directory
tasks.register<Copy>("copyDokkaToDocs") {
    dependsOn("dokkaHtmlMultiModule")
    from("build/dokka/htmlMultiModule")
    into("docs/docs/dokka")
}

// Task to prepare all documentation
tasks.register("prepareAllDocs") {
    dependsOn(":progress4j-api:generateApiJavadoc")
    dependsOn("copyDokkaToDocs")
}

subprojects {
    apply(plugin = "org.jetbrains.dokka")
    // Need to apply the Kotlin plugin for Dokka to run correctly.
    apply(plugin = "org.jetbrains.kotlin.jvm")

    extensions.configure<DokkaExtension> {
        dokkaSourceSets {
            configureEach {
                includes.from("module.md")

                // Suppress a package
                perPackageOption {
                    matchingRegex.set(""".*\.impl.*""")
                    suppress.set(true)
                }

                documentedVisibilities.set(setOf(VisibilityModifier.Public, VisibilityModifier.Protected))

                jdkVersion.set(17)

                skipDeprecated.set(true)
            }
        }
    }
}
