plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.10.4"
}

group = "bg.kostov"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    implementation("org.apache.jena:jena-arq:4.10.0") {
        exclude(group = "org.slf4j")
        exclude(group = "org.apache.logging.log4j")
    }
    implementation("io.github.jason-lang:jason-interpreter:3.3.0") {
        exclude(group = "net.sf.ingenias", module = "jade")
    }
    implementation("javax.json:javax.json-api:1.1.4")
    implementation("org.glassfish:javax.json:1.1.4")
    intellijPlatform {
        local("/Applications/IntelliJ IDEA.app")
        bundledPlugin("com.intellij.modules.json")
        bundledPlugin("com.intellij.modules.xml")
        bundledPlugin("com.intellij.java")
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Kostov — Ontology, OWL, Prolog & JaCaMo"
        version = "1.0.0"
        ideaVersion {
            sinceBuild = "253"
            untilBuild = provider { null }
        }
    }
    buildSearchableOptions = false
}
