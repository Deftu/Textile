# Textile

Textile is a Kotlin library for styled text. Build a message once, then show it in Minecraft, Discord, a terminal or
Compose.

[![CurseForge Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/curseforge_64h.png)](https://www.curseforge.com/minecraft/mc-mods/textile)
[![Modrinth Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/available/modrinth_64h.png)](https://modrinth.com/mod/textile-library)  
[![Discord Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/discord-singular_64h.png)](https://discord.gg/ubpYRpUknB)
[![GitHub Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/social/github-singular_64h.png)](https://github.com/Deftu/Textile)  
[![Ko-Fi Badge](https://raw.githubusercontent.com/intergrav/devins-badges/v2/assets/cozy/donate/kofi-singular_64h.png)](https://ko-fi.com/Deftu)

```kotlin
val welcome = MCText {
    color(TextColors.GRAY)
    +"Welcome back, Steve! "
    literal("[Rules]") {
        color(TextColors.AQUA)
        hover("Read them before you play")
        runCommand("/rules")
    }
}

val component = welcome.asVanilla()    // a Minecraft component
val legacy = welcome.toLegacyString()  // a string with § codes
```

## Modules

| Artifact | Use it for |
| --- | --- |
| `textile` | Text, styles and renderers. Every other module includes it. |
| `textile-ansi` | Terminals |
| `textile-discord` | Discord messages |
| `textile-compose` | Compose Multiplatform |
| `textile-minecraft` | Minecraft colours, styles, translations and `§` codes, without the game |
| `textile-compose-minecraft` | Minecraft text in Compose |
| `textile-minecraft-platform-<minecraft>-<loader>` | Minecraft mods. Converts to and from the game's own text and Adventure. |

The mod runs on Fabric, NeoForge, Forge and Ornithe. See the
[supported Minecraft versions](docs/minecraft-mod.md#supported-versions).

## Installation

![Latest version](https://maven.deftu.dev/api/badge/latest/releases/dev/deftu/textile?color=C33F3F&name=Textile)

```kts
repositories {
    mavenCentral()
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    implementation("dev.deftu:textile-discord:<version>")
}
```

<details>
    <summary>Groovy</summary>

```gradle
repositories {
    mavenCentral()
    maven { url = "https://maven.deftu.dev/releases" }
}

dependencies {
    implementation "dev.deftu:textile-discord:<version>"
}
```

</details>

The Compose modules also need `google()`. For a Minecraft mod, follow the [mod setup](docs/minecraft-mod.md#setup)
instead.

## Documentation

- [Getting started](docs/getting-started.md)
- [Working with text](docs/text.md)
- [Discord](docs/discord.md)
- [Terminals](docs/ansi.md)
- [Minecraft text](docs/minecraft.md)
- [Minecraft mods](docs/minecraft-mod.md)
- [Adventure](docs/adventure.md)
- [Compose](docs/compose.md)
- [Mapping styles between targets](docs/style-mapping.md)
- [Adding your own target](docs/custom-targets.md)

---

[![BisectHosting](https://www.bisecthosting.com/partners/custom-banners/8fb6621b-811a-473b-9087-c8c42b50e74c.png)](https://bisecthosting.com/deftu)

---

**This project is licensed under [AGPL-3.0-or-later][agpl]**\
**&copy; 2026 Deftu**

[agpl]: LICENSE.md
