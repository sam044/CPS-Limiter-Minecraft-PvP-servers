plugins {
    java
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
    maven {
        name = "spigot-repo"
        url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }
}

dependencies {
    // Spigot API (from local libs folder)
    compileOnly(files("libs/spigot-1.7.10-R0.1.jar"))
    
    // ProtocolLib (optional, only if using packet mode)
    compileOnly(files("libs/ProtocolLib-3.6.5.jar"))
    
    // Test dependencies
    testImplementation("junit:junit:4.13.2")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }
    
    jar {
        archiveFileName.set("${project.name}.jar")
        from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    }
}

