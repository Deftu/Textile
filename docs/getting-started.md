# Getting started

## Pick a module

Add the module for the place your text ends up. It brings the core `textile` module with it.

| You are writing | Add |
| --- | --- |
| A Discord bot | `textile-discord` |
| A command-line program | `textile-ansi` |
| A Compose app | `textile-compose` |
| A launcher, chat bridge or server plugin that handles Minecraft text | `textile-minecraft` |
| A Minecraft mod | `textile-minecraft-platform-<minecraft>-<loader>`, see [Minecraft mods](minecraft-mod.md) |

```kts
repositories {
    mavenCentral()
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    implementation("dev.deftu:textile-discord:<version>")
}
```

Every module except the mod is a Kotlin Multiplatform library.

| Modules | Targets |
| --- | --- |
| `textile`, `textile-ansi`, `textile-discord`, `textile-minecraft` | JVM (Java 8 and newer), JavaScript, WebAssembly, Linux x64, Windows x64, macOS, iOS, tvOS, watchOS |
| `textile-compose`, `textile-compose-minecraft` | JVM (Java 11 and newer), JavaScript, WebAssembly, macOS on ARM, iOS |

The iOS simulator build only runs on ARM Macs.

## Build a message

`DiscordText`, `AnsiText`, `ComposeText` and `MCText` each have a builder. They work the same way and differ in the
styles and content they offer.

```kotlin
val notice = DiscordText {
    bold("Maintenance")
    +" starts soon, see "
    channel(channelId)
    +". "
    italic {
        +"It takes about "
        bold("10 minutes")
        +"."
    }
}
```

- `+"text"` adds plain text.
- `bold("text")` adds bold text.
- `bold { }` adds a block where everything is bold.
- `bold()` makes the block you are in bold, including what you added before it.

## Render it

```kotlin
val markdown = DiscordText.render(notice)
```

That gives you a string to send:

```text
**Maintenance** starts soon, see <#1234>. *It takes about **10 minutes**.*
```

Rendering escapes the text inside a message. If `name` is `@everyone` or `**bold**`, then `DiscordText { +name }` shows
those characters and pings nobody.

## Next

[Working with text](text.md) covers styles, searching and replacing. After that, read the page for your target:
[Discord](discord.md), [terminals](ansi.md), [Minecraft text](minecraft.md), [Minecraft mods](minecraft-mod.md) or
[Compose](compose.md).
