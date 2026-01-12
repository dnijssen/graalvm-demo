import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    kotlin("jvm") version "2.3.0"
    kotlin("plugin.spring") version "2.3.0"
    id("org.springframework.boot") version "4.0.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "0.11.3"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
}

kotlin {
    compilerOptions {
        apiVersion.set(KotlinVersion.KOTLIN_2_2)
        languageVersion.set(KotlinVersion.KOTLIN_2_2)
        jvmTarget.set(JvmTarget.JVM_25)
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

testing {
    suites {
        configureEach {
            if (this is JvmTestSuite) {
                useJUnitJupiter()
                dependencies {
                    implementation("org.springframework.boot:spring-boot-starter-amqp-test")
                    implementation("org.springframework.boot:spring-boot-starter-webflux-test")
                    implementation("io.projectreactor:reactor-test")
                    implementation("org.jetbrains.kotlin:kotlin-test-junit5")
                    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
                    runtimeOnly("org.junit.platform:junit-platform-launcher")
                    implementation("org.awaitility:awaitility")
                    implementation("org.awaitility:awaitility-kotlin")
                    implementation("org.springframework.boot:spring-boot-testcontainers")
                    implementation("org.testcontainers:testcontainers-junit-jupiter")
                    implementation("org.testcontainers:testcontainers-rabbitmq")
                }
            }
        }
        val test by getting(JvmTestSuite::class) {
            // Nothing here..
        }
        register<JvmTestSuite>("integrationTest") {
            sources {
                kotlin
                resources
            }
            dependencies {
                implementation(project())
            }
            targets {
                all {
                    testTask.configure {
                        shouldRunAfter(test)
                    }
                }
            }
        }
    }
}

configurations.named("integrationTestImplementation") {
    extendsFrom(configurations.implementation.get())
}

tasks.named("check") {
    dependsOn(testing.suites.named("integrationTest"))
}

graalvmNative {
    binaries {
        named("main") {
            buildArgs.addAll(
                "--static",
                "--libc=musl"
            )
        }
    }
    registerTestBinary("integrationTest") {
        usingSourceSet(sourceSets.getByName("integrationTest"))
        forTestTask(tasks.named<Test>("integrationTest"))
    }
}
