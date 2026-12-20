plugins {
    `java-library`
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "me.geso.jdbctracer"
// Release builds get the version from the GitHub release tag (see .github/workflows/release.yml).
version = System.getenv("LIB_VERSION") ?: "0.0.0-SNAPSHOT"
description = "JDBC tracer"

repositories {
    mavenCentral()
}

dependencies {
    // Lombok is only needed at compile time (it used to leak into the POM as a runtime dependency).
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")

    // Mockito 4.x is the last line that runs on Java 8.
    testImplementation("org.mockito:mockito-core:4.11.0")
    // Newer Byte Buddy so the mocks also work on recent JDKs (25).
    testImplementation("net.bytebuddy:byte-buddy:1.18.17")
    testImplementation("net.bytebuddy:byte-buddy-agent:1.18.17")
    // H2 2.2.x is the last line that runs on Java 8.
    testImplementation("com.h2database:h2:2.2.224")
    testImplementation("junit:junit:4.13.2")
    // AssertJ 3.x still supports Java 8.
    testImplementation("org.assertj:assertj-core:3.27.7")
}

// The library still targets Java 8 bytecode so existing users are not cut off.
// Gradle itself needs JDK 17+ to run; javac's --release flag produces Java 8 class files.
tasks.withType<JavaCompile>().configureEach {
    options.release = 8
    options.encoding = "UTF-8"
    // Silence "source value 8 is obsolete" from newer JDKs.
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-options", "-Xlint:-processing"))
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// CI runs the tests on each LTS JDK. Pass -PtestJavaVersion=8 (etc.) to run them on that JDK
// through a Gradle toolchain instead of the JDK running Gradle.
val testJavaVersion = providers.gradleProperty("testJavaVersion")

tasks.test {
    if (testJavaVersion.isPresent) {
        javaLauncher = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(testJavaVersion.get())
        }
    }
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    coordinates("me.geso.jdbctracer", "jdbc-tracer-core", version.toString())

    pom {
        name = "me.geso.jdbctracer"
        description = project.description
        url = "https://github.com/tokuhirom/jdbc-tracer"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "tokuhirom"
                name = "Tokuhiro Matsuno"
                email = "tokuhirom@gmail.com"
            }
        }
        scm {
            url = "https://github.com/tokuhirom/jdbc-tracer"
            connection = "scm:git:https://github.com/tokuhirom/jdbc-tracer.git"
            developerConnection = "scm:git:ssh://git@github.com/tokuhirom/jdbc-tracer.git"
        }
    }
}
