plugins {
    kotlin("jvm") version "2.5.0"
    application
}

group = "br.com.sf"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")
}

dependencies {

    implementation("io.rsocket:rsocket-core:1.1.5")
    implementation("io.rsocket:rsocket-transport-netty:1.1.5")

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(kotlin("test"))
}
