# Minecraft mods

The Textile mod converts between Textile's text and the game's own. It includes `textile` and `textile-minecraft`, so
everything in [Minecraft text](minecraft.md) works too.

## Supported versions

| Minecraft | Loaders | `<minecraft>-<loader>` |
| --- | --- | --- |
| 26.4.1 | Fabric, NeoForge | `26.4-fabric`, `26.4-neoforge` |
| 26.4 | Fabric | `26.4-fabric` |
| 26.3 | Fabric, NeoForge | `26.3-fabric`, `26.3-neoforge` |
| 26.2 | Fabric, NeoForge | `26.2-fabric`, `26.2-neoforge` |
| 26.1.2 | Fabric, NeoForge | `26.1-fabric`, `26.1-neoforge` |
| 26.1 and 26.1.1 | Fabric | `26.1-fabric` |
| 1.21.11 | Fabric, NeoForge | `1.21.11-fabric`, `1.21.11-neoforge` |
| 1.21.1 | Fabric, NeoForge | `1.21.1-fabric`, `1.21.1-neoforge` |
| 1.21 | Fabric | `1.21.1-fabric` |
| 1.20.1 | Fabric, Forge | `1.20.1-fabric`, `1.20.1-forge` |
| 1.8.9 | Ornithe | `1.8.9-ornithe` |

## Setup

```kts
repositories {
    maven("https://maven.deftu.dev/releases")
}

dependencies {
    modImplementation("dev.deftu:textile-minecraft-platform-1.21.1-fabric:<version>")
}
```

Use `implementation` instead of `modImplementation` on NeoForge, and on Fabric for 26.1 and newer.

Players also need Kotlin, which comes from Fabric Language Kotlin on Fabric and Ornithe, and from Kotlin for Forge on
NeoForge and Forge.

You can ask players to install Textile, or bundle it with your mod. To require it on Fabric or Ornithe, add its mod ID to
`fabric.mod.json`:

```json
"depends": {
    "textile": "*"
}
```

## Bundling Textile

If several mods bundle Textile, the loader uses only the newest copy.

```kts
dependencies {
    include("dev.deftu:textile-minecraft-platform-1.21.1-fabric:<version>") { isTransitive = false }
}
```

On NeoForge and Forge, use `jarJar` instead of `include`.

Bundle any other Textile modules you use as well. Use their `-jvm` names, because the loader compares those to find out
whether two mods bundle the same library:

```kts
dependencies {
    include("dev.deftu:textile-compose-jvm:<version>") { isTransitive = false }
    include("dev.deftu:textile-compose-minecraft-jvm:<version>") { isTransitive = false }
}
```

### Compose in a mod

The Compose modules don't bring Compose along. If a library mod you depend on already includes it, use
that copy. If not, bundle Compose yourself.

On NeoForge and Forge for 1.21.1 and older, merge its jars into one, because the loader rejects two jars that share a
package.

## Converting text

```kotlin
import dev.deftu.textile.minecraft.platform.asTextile
import dev.deftu.textile.minecraft.platform.asVanilla

val component = message.asVanilla()
val text = component.asTextile()
```

`asVanilla` and `asTextile` also convert styles, click events and hover events.

From Java, use `VanillaText`:

```java
Component component = VanillaText.convert(message);
Text text = VanillaText.wrap(component);
```

`VanillaStyles`, `VanillaColors`, `ClickEvents` and `HoverEvents` have the same two methods.

A component keeps its translations, selectors and other content when you convert it to Textile and back. If Textile has no
type for something, such as content from another mod, it keeps the original and returns that.

## Items and entities on hover

These need the game, so they are extension functions and have their own import:

```kotlin
import dev.deftu.textile.minecraft.platform.hover

val holding = MCText {
    +"Holding "
    literal("this") { hover(player.mainHandItem) }
}
```

`hover` also accepts an entity.

## Showing text in the game

`MCAudience` is someone you can show text to. It has three functions:

| Function | Where the text appears |
| --- | --- |
| `sendChat` | In the chat |
| `sendActionBar` | Above the hotbar, for a few seconds |
| `showTitle` | In the middle of the screen, with a subtitle if you add one |

Code that takes an `MCAudience` works for one player, a group or a whole server:

```kotlin
fun announce(audience: MCAudience) {
    audience.sendChat(MCText { +"The game starts in 5 minutes" })
    audience.showTitle(MCTitle(MCText { +"Get ready" }, subtitle = MCText { +"5 minutes left" }, stay = 100))
}
```

`MCTitle` also has `fadeIn` and `fadeOut`. All three times are in ticks, and there are 20 ticks in a second.

### On the server

Players don't need Textile to see these messages.

```kotlin
import dev.deftu.textile.minecraft.platform.asAudience

announce(player.asAudience())
announce(server.asAudience())
announce(MCAudience.of(first.asAudience(), second.asAudience()))
```

`server.asAudience()` reaches everyone who is online at that moment. The server's console gets the chat messages too, but
it can't show action bars or titles.

From Java, use `VanillaAudiences.wrap(player)` and `VanillaAudiences.wrap(server)`.

### On the client

`ClientAudience` shows text to the player at this computer, and nobody else sees it. To change or remove a chat line
later, use `ClientChat`:

```kotlin
import dev.deftu.textile.minecraft.platform.client.ClientChat

val line = ClientChat.show(MCText { +"Uploading..." })
line.replace(MCText { +"Uploaded" })
line.remove()
```

`replace` keeps the line in its place. It does nothing once the line is gone, for example after the player clears the
chat. A server can't change or remove a line it has sent, because Minecraft has no message for that.

The package `dev.deftu.textile.minecraft.platform.client` only works on the client. Using it on a dedicated server
crashes, so call it from your client code only.

You can call all of these from any thread.

### Limits on 1.8.9

Titles and action bars only have the sixteen built-in colours there, like all text on 1.8.9.

## Changing text while the game draws it

`FormattedTextRewriter` changes what the game is about to draw, for example to rename something everywhere on screen. Every
character keeps its style. It needs Minecraft 1.20.1 or newer.

You write a `TextReplacer`. It gets every piece of text, and returns `null` to leave it alone:

```kotlin
class WordReplacer(private val from: String, private val to: String) : TextReplacer {
    private class Cached(val original: String, val replacement: TextReplacement)

    private val cache = ArrayList<Cached>()

    override fun replace(text: CharSequence): TextReplacement? {
        if (from !in text) {
            return null
        }

        for (index in cache.indices) {
            val cached = cache[index]
            if (cached.original.contentEquals(text)) {
                return cached.replacement
            }
        }

        if (cache.size >= 100) {
            cache.clear()
        }

        val replacement = TextReplacement.replaceAll(text, from, to) ?: return null
        cache.add(Cached(text.toString(), replacement))
        return replacement
    }
}
```

Then call the rewriter from your mixin:

```kotlin
val rewriter = FormattedTextRewriter(WordReplacer("Creeper", "Cat"))

fun rewrite(sequence: FormattedCharSequence): FormattedCharSequence {
    return rewriter.rewrite(sequence)
}
```

This runs for every piece of text in every frame, so keep the replacer fast:

- Return `null` as early as you can. The rewriter then returns the original without allocating anything.
- Return the same `TextReplacement` object for the same text, as the cache above does. The rewriter can then reuse what it
  built in an earlier frame.
- Don't store `text`, because its buffer is reused after the call. Store `text.toString()`, but only for text you haven't
  seen yet, because it makes a new string every time.

If you only want to change styles, use `mapStyles`. To turn text the game has already laid out into Textile text, use
`asTextile`.

```kotlin
import dev.deftu.textile.minecraft.platform.asTextile
import dev.deftu.textile.minecraft.platform.mapStyles

val white = sequence.mapStyles { style -> style.withColor(0xFFFFFF) }
val text = sequence.asTextile()
```
