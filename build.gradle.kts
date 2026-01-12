plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    id("org.springframework.boot") version "3.5.9"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "0.11.3"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

testing {
    suites {
        configureEach {
            if (this is JvmTestSuite) {
                useJUnitJupiter()
                dependencies {
                    implementation("org.springframework.boot:spring-boot-starter-test")
                    implementation("io.projectreactor:reactor-test")
                    implementation("org.jetbrains.kotlin:kotlin-test-junit5")
                    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
                    runtimeOnly("org.junit.platform:junit-platform-launcher")
                    implementation("org.awaitility:awaitility")
                    implementation("org.awaitility:awaitility-kotlin")
                    implementation("org.springframework.boot:spring-boot-testcontainers")
                    implementation("org.testcontainers:junit-jupiter")
                    implementation("org.testcontainers:rabbitmq")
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
