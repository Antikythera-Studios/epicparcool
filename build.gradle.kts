plugins {
    `java-library`
    alias(libs.plugins.moddevgradle)
    alias(libs.plugins.publisher)
}

val mod_id: String by project
val mod_version: String by project
val mod_group_id: String by project

val minecraftVersion: String = libs.versions.minecraft.get()
val forgeVersion: String = libs.versions.forge.get()

val mixinConfig = "mixins.$mod_id.json"

group = mod_group_id
version = "$mod_version-mc$minecraftVersion-forge"

base {
    archivesName.set("epic-parcool")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    withSourcesJar()
}

legacyForge {
    version = "${libs.versions.minecraft.get()}-$forgeVersion"

    parchment {
        mappingsVersion.set(libs.versions.parchment.get())
        minecraftVersion.set(libs.versions.minecraft.get())
    }

    runs {
        create("client") {
            client()
        }

        create("server") {
            server()
            programArgument("--nogui")
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = org.slf4j.event.Level.DEBUG
        }
    }

    mods {
        create(mod_id) {
            sourceSet(sourceSets.main.get())
        }
    }
}

mixin {
    add(sourceSets.main.get(), "mixins.$mod_id.refmap.json")
    config(mixinConfig)
}

repositories {
    mavenCentral()

    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    annotationProcessor(libs.mixin) { artifact { classifier = "processor" } }

    modImplementation(libs.epicfight)
    modImplementation(libs.parcool)
}

tasks.processResources {
    val replaceProperties = listOf(
        "minecraft_version_range",
        "forge_version_range",
        "loader_version_range",
        "epicfight_version_range",
        "parcool_version_range",
        "mod_id",
        "mod_name",
        "mod_license",
        "mod_version",
        "mod_authors",
        "mod_description"
    ).associateWith { providers.gradleProperty(it).get() }

    inputs.properties(replaceProperties)

    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) {
        expand(replaceProperties)
    }
}

tasks.jar {
    manifest.attributes("MixinConfigs" to mixinConfig)
    from("LICENSE")
    from("LICENSE-ASSETS")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

val discordLimit = 2000
val changelogUrl = "https://github.com/Antikythera-Studios/epicparcool/blob/$minecraftVersion/CHANGELOG.md"

fun findChangelog(): String? =
    Regex("""## \[${Regex.escape(mod_version)}] - \d{4}-\d{2}-\d{2}\R(.*?)(?=\R### For Devs|\R## \[.*?] |\Z)""", RegexOption.DOT_MATCHES_ALL)
        .find(file("CHANGELOG.md").readText())?.groupValues?.get(1)?.trim()

fun shorten(text: String, limit: Int): String {
    if (text.length <= limit) return text

    val footer = "\n\n[See the full changelog](<$changelogUrl>)"
    val result = StringBuilder()

    for (entry in text.split(Regex("\n(?! )"))) {
        if (result.length + entry.length + 1 + footer.length > limit) break
        result.append(entry).append("\n")
    }

    return result.toString().trim() + footer
}

publishMods {
    val latestChangelog = findChangelog()

    if (latestChangelog == null) {
        logger.info("Publishing is off: no dated entry for $mod_version in CHANGELOG.md")
        return@publishMods
    }

    dryRun = providers.gradleProperty("publishDryRun").map { it.toBoolean() }.orElse(false)
    type = STABLE
    displayName = "Epic ParCool $mod_version"
    modLoaders.add("forge")
    file = tasks.named<org.gradle.jvm.tasks.Jar>("reobfJar").flatMap { it.archiveFile }
    additionalFiles.from(tasks.named("sourcesJar"))
    changelog = "$latestChangelog\n\n**Tested against:**\n- **Forge:** $forgeVersion\n- **Minecraft:** $minecraftVersion"

    curseforge {
        accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        projectId = providers.gradleProperty("curseforge_project_id")
        projectSlug = "official-epic-fight-x-parcool"
        minecraftVersions.add(minecraftVersion)
        clientRequired = true
        serverRequired = true
        requires("epic-fight-mod", "parcool")
    }

    modrinth {
        accessToken = providers.environmentVariable("MODRINTH_TOKEN")
        projectId = "NfOLe8St"
        minecraftVersions.add(minecraftVersion)
        requires("epic-fight", "parcool")
    }

    discord {
        webhookUrl = providers.environmentVariable("DISCORD_WEBHOOK")
        dryRunWebhookUrl = providers.environmentVariable("DRY_RUN_DISCORD_WEBHOOK")
        username = "Update Notification"
        avatarUrl = "https://i.imgur.com/FrxDviN.png"

        val header = "<@&1074034800849059930>\n# Epic ParCool $mod_version is out!\nMinecraft version: $minecraftVersion\nForge version: $forgeVersion\n"
        content = header + shorten(latestChangelog, discordLimit - header.length)

        style {
            look = "MODERN"
            link = "EMBED"
            thumbnailUrl = "https://raw.githubusercontent.com/Antikythera-Studios/epicparcool/$minecraftVersion/src/main/resources/epicparcool_logo.png"
        }
    }
}
