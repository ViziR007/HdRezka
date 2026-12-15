plugins {
    java
    id("io.qameta.allure") version "3.0.0"
}

group = "com.automationexercise"
version = "1.0.0"

repositories {
    mavenCentral()
}

val TEST_PROPERTIES = setOf("baseUrl", "browser", "headless", "timeout", "browserSize")
val selenideVersion = "7.13.0"
val allureVersion = "2.29.1"
// Version of the Allure report tool (allure-commandline), released separately from the adapters above.
val allureReportVersion = "2.46.2"

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.jupiter:junit-jupiter-params")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation("com.codeborne:selenide:$selenideVersion")
    testImplementation("org.assertj:assertj-core:3.27.3")

    testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
    testImplementation("io.qameta.allure:allure-junit5")
    testImplementation("io.qameta.allure:allure-selenide")

    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.16")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 21
}

allure {
    version = allureReportVersion
    adapter {
        frameworks {
            junit5 {
                adapterVersion = allureVersion
            }
        }
    }
}

tasks.test {
    useJUnitPlatform {
        // ./gradlew test -Ptags=smoke  -> runs only tests tagged "smoke"
        project.findProperty("tags")?.toString()?.let { includeTags(it) }
    }

    // Forward -Dbrowser=..., -Dheadless=... etc. from the command line to the test JVM.
    systemProperties(System.getProperties().filterKeys { it.toString() in TEST_PROPERTIES }
        .mapKeys { it.key.toString() })

    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
