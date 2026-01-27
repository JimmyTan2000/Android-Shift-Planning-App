plugins {
    kotlin("jvm")
    application
}

group = "com.example"
version = "0.0.1"

application {
    mainClass.set("com.example.server.ApplicationKt")
}


kotlin {
    jvmToolchain(21)
}

dependencies {
    //ktor
    implementation("io.ktor:ktor-server-core-jvm:2.3.7")
    implementation("io.ktor:ktor-server-netty-jvm:2.3.7")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:2.3.7")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:2.3.7")

    //logs
    implementation("ch.qos.logback:logback-classic:1.4.14")

    //websocket -> live update
    implementation("io.ktor:ktor-server-websockets:2.3.7")
}
