buildscript {
    configurations.named("classpath") {
        val patched = mapOf(
    "org.apache.commons:commons-lang3" to "3.18.0",
    "com.google.guava:guava" to "33.8.0-jre",
    "com.google.protobuf:protobuf-java" to "3.25.5",
    "commons-io:commons-io" to "2.18.0",
    "org.apache.commons:commons-compress" to "1.27.1",
    "org.bitbucket.b_c:jose4j" to "0.9.6",
    "org.jdom:jdom2" to "2.0.6.1"
)
resolutionStrategy.eachDependency {
    val key = "${requested.group}:${requested.name}"
    val replacement = when {
        key == "com.google.devtools.ksp:symbol-processing-gradle-plugin" -> "2.3.14"
        key == "org.jetbrains.kotlin:kotlin-gradle-plugin" -> "2.4.20"
        requested.group == "io.netty" && requested.name in setOf("netty-common","netty-buffer","netty-transport","netty-resolver","netty-resolver-dns","netty-codec","netty-codec-http","netty-codec-http2","netty-codec-socks","netty-codec-dns","netty-handler","netty-handler-proxy","netty-transport-native-unix-common","netty-transport-classes-epoll","netty-transport-native-epoll","netty-transport-classes-kqueue","netty-transport-native-kqueue","netty-bom") -> "4.1.141.Final"
        requested.group == "org.bouncycastle" && requested.name in setOf("bcprov-jdk18on","bcpkix-jdk18on","bcutil-jdk18on") -> "1.87"
        else -> patched[key]
    }
    if (replacement != null) {
        useVersion(replacement)
        because("Lernova M2.2 OSV remediation; validate resolved graph and compatibility")
    }
}
    }
}
plugins {
    id("com.android.application") version "9.5.3" apply false

    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
    id("com.google.devtools.ksp") version "2.3.14" apply false
}
