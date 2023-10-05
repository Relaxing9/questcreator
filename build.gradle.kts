@file:Suppress("SpellCheckingInspection")

plugins {
    java
    id("com.github.johnrengelman.shadow") version "7.1.2"
}

group = "com.guillaumevdn"
version = "6.47.1"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://maven.citizensnpcs.co/repo")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.rosewooddev.io/repository/public/")
}

dependencies {
    compileOnly(project(":gcore"))
    compileOnly("org.spigotmc:spigot-api:1.20.2-R0.1-SNAPSHOT")
    compileOnly("net.citizensnpcs:citizens-main:2.0.30-SNAPSHOT") { exclude(group = "*", module = "*") }
    compileOnly("me.clip:placeholderapi:2.11.3")
    compileOnly(files("lib/NexEngine.jar"))
    compileOnly(files("lib/AdvancedMobArena-7.5.10.jar"))
    compileOnly(files("lib/AutoSell-1.9.0.jar"))
    compileOnly(files("lib/DreamFish-4.4.6.jar"))
    compileOnly(files("lib/AgarthaLib.jar"))
    compileOnly(files("lib/Citizens-2.0.24.jar"))
    compileOnly(files("lib/FeatherBoard-4.11.1.jar"))
    compileOnly(files("lib/Heroes.jar"))
    compileOnly(files("lib/JobsReborn_4.9.5.jar"))
    compileOnly(files("lib/Magic-7.9.11.jar"))
    compileOnly(files("lib/PhatLoots_4.2.3.jar"))
    compileOnly(files("lib/PhatLoots-5.0.0.jar"))
    compileOnly(files("lib/PlaceholderAPI-2.10.9.jar"))
    compileOnly(files("lib/HolographicDisplays116.jar"))
    compileOnly(files("lib/GangsPlus-2.10.0.jar"))
    compileOnly(files("lib/Denizen-1.1.4-b1712-REL.jar"))
    compileOnly(files("lib/RacesOfThana-3.0.5.jar"))
    compileOnly(files("lib/VotingPlugin.jar"))
    compileOnly(files("lib/Guilds-3.5.5.6-DEV.jar"))
    compileOnly(files("lib/mcMMO_179.jar"))
    compileOnly(files("lib/AdvancedSpawnersAPI.jar"))
    compileOnly(files("lib/SkillAPI-v3.108.jar"))
    //    compileOnly(files("lib/QuantumRPG-5.10.2.jar"))
    compileOnly(files("lib/Parties-3.0.4.jar"))
    compileOnly(files("lib/spigot-1.17-original.jar"))
    compileOnly(files("lib/Dynmap-3.2-beta-2-spigot.jar"))
    compileOnly(files("lib/GPS.jar"))
    compileOnly(files("lib/Shopkeepers-2.13.3.jar"))
    compileOnly(files("lib/FastCraft-3.2.10.jar"))
    compileOnly(files("lib/MMOItems-6.6.1.jar"))
    compileOnly(files("lib/TokenEnchant-18.29.35.jar"))
    compileOnly(files("lib/VotingPlugin_5.13.6_1.8.jar"))
    compileOnly(files("lib/MMOLib-1.2.8.jar"))
    compileOnly(files("lib/MythicLib-1.3.jar"))
    compileOnly(files("lib/MythicMobs-4.11.0-BETA.jar"))
    compileOnly(files("lib/MythicMobs-5.0.2.jar"))
    compileOnly(files("lib/Boss-4.3.11.jar"))
    compileOnly(files("lib/NuVotifier_2.7.3.jar"))
    compileOnly(files("lib/MMOCore-1.9.4.jar"))
    compileOnly(files("lib/SuperiorSkyblock2-1.11.0-b728.jar"))
    compileOnly(files("lib/PinataParty-2.48.4_1.jar"))
    compileOnly(files("lib/dungeonsxl-dist-0.18-SNAPSHOT-1149.jar"))
    compileOnly(files("lib/bedrock-1.2.4.jar"))
    compileOnly(files("lib/WildStacker-2022.6.jar"))
}

tasks.processResources {
    filesMatching("plugin.yml") {
        expand("version" to project.version)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.shadowJar {
    archiveFileName.set("QuestCreator.jar")
}

tasks.register("copyFiles") {
    dependsOn("shadowJar")

    doLast {
        copy {
            from("$buildDir/libs/QuestCreator.jar")
            into("C:/Users/vande/Desktop/Dropbox/Development/Spigot servers/1.20/plugins")
        }
    }
}
