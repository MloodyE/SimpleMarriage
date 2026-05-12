plugins {
    id("java")
    id("com.gradleup.shadow") version "8.3.8"
}

group = "pl.mloodye"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()

    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://storehouse.okaeri.eu/repository/maven-public/")
    maven("https://repo.panda-lang.org/releases")
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")

    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")
    implementation("eu.okaeri:okaeri-configs-yaml-bukkit:5.0.13")
    implementation("dev.rollczi:litecommands-bukkit:3.10.9")
    implementation("com.zaxxer:HikariCP:7.0.2")
    implementation("com.h2database:h2:2.2.224")
    implementation("org.bstats:bstats-bukkit:3.2.1")
}

tasks.shadowJar {
    relocate("eu.okaeri", "pl.mloodye.marriage.libs.okaeri")
    relocate("dev.rollczi", "pl.mloodye.marriage.libs.rollczi")
    relocate("panda", "pl.mloodye.marriage.libs.panda")
    relocate("com.zaxxer", "pl.mloodye.mariage.libs.hikari")
    relocate("com.h2database", "pl.mloodye.mariage.libs.h2")
    relocate("org.bstats", "pl.mloodye.marriage.libs.bstats")


    destinationDirectory.set(rootProject.layout.buildDirectory.dir("libs-out/"))
    archiveClassifier.set("")
    archiveFileName.set("${project.name}.jar")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}