plugins {
    id("java")
    application
}

group = "ru.teamscore"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

configurations {
    implementation {
        resolutionStrategy.failOnVersionConflict()
    }
}

dependencies {
    implementation(libs.postgresql)
    implementation(libs.dotenv)
    implementation(libs.picnic)
    implementation(libs.hikariCP)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}