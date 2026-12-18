plugins {
    id("kotlin-conventions")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.8.0")
    testImplementation("org.assertj:assertj-core:3.20.2")
    testImplementation("io.mockk:mockk:1.13.17")
}
repositories {
    mavenCentral()
}
