plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.15")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.25.0")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(27)) }
}

javafx {
    version = "27.0.1"
    modules("javafx.controls", "javafx.fxml")
}

application {
    mainModule.set("socialnetwork")
    mainClass.set("gui.StartApplication")
}

tasks.test { useJUnitPlatform() }

tasks.javadoc {
    (options as CoreJavadocOptions).addStringOption("-show-packages", "all")
}