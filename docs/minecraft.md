# Minecraft text

`textile-minecraft` has Minecraft's colours, styles, events and translations. It does not need the game, so you can use it
in a Discord bridge, a launcher or a server plugin. In a mod, use the [mod artifact](minecraft-mod.md), which includes
this module.

```kotlin
val trade = MCText {
    color(TextColors.GRAY)
    +"Alex wants to trade. "
    literal("[Accept]") {
        color(TextColors.GREEN)
        bold()
        hover("Open the trade")
        runCommand("/trade accept Alex")
    }
}
```

## What the builder has

| Kind | Functions |
| --- | --- |
| Styles | `bold`, `italic`, `underlined`, `strikethrough`, `obfuscated`, `color`, `font`, `shadowColor` |
| On click | `openUrl`, `runCommand`, `suggestCommand`, `copyToClipboard`, `clickEvent` |
| On shift-click | `insertion`, which puts text in the chat box |
| On hover | `hover`, `hoverEvent` |
| Content | `translatable`, `translatableWithFallback`, `keybind`, `score`, `selector` |

Colours, fonts, shadows, insertions and events apply to the whole block. To style one part, put them in a
`literal("...") { }`.

Minecraft ignores `shadowColor` (`0xAARRGGBB`) before 1.21.4. 1.8.9 has no fonts and no copy to clipboard.

## Colours

`TextColors` has the sixteen built-in colours. You can also use any other colour:

```kotlin
val orange = MCText { color(0xFF8800); +"Orange" }
val alsoOrange = MCText { color(TextColors.hex("#FF8800")); +"Orange" }
```

1.8.9 only has the sixteen, so Textile uses the nearest one there. To choose it yourself, add a fallback:

```kotlin
val orange = TextColor(0xFF8800).withFallback(TextColors.GOLD)
```

## Translations, keys and scores

```kotlin
MCText.translatable("multiplayer.player.joined", name)
MCText.translatableWithFallback("mymod.saved", "Saved %s", fileName)
MCText.keybind("key.jump")
MCText.score("Alex", "kills")
MCText.selector("@e[type=pig]")
```

Arguments can be text with its own styles.

In the game, translations use the player's language and `keybind` shows the key they have bound. Only the server can
resolve scores and selectors. A client shows nothing for a score, and the pattern itself for a selector.

Outside the game, a translation shows its fallback or its key. To get real translations, for example from a language
file, set your own `MinecraftPlatform`:

```kotlin
class LanguageFile(private val translations: Map<String, String>) : MinecraftPlatform {
    override val hasHexColors = true
    override val language = translations

    override fun translate(key: String, fallback: String?) = translations[key] ?: fallback ?: key

    override fun keybindName(action: String) = translate(action, null)

    override fun scoreValue(holder: String, objective: String) = ""
}
```

```kotlin
MinecraftPlatform.current = LanguageFile(translations)
```

Text caches its translation until `language` changes, so set a new `LanguageFile` when you switch languages.

## Showing text to players

`MCAudience` is an interface for anything that can show chat messages, action bars and titles. The mod has
[ready-made ones](minecraft-mod.md#showing-text-in-the-game) for players, servers and the client. Outside a mod, write your
own:

```kotlin
class ConsoleAudience : MCAudience {
    override fun sendChat(text: Text) = println(text.string)

    override fun sendActionBar(text: Text) = Unit

    override fun showTitle(title: MCTitle) = println(title.title.string)
}
```

`MCAudience.of(first, second)` combines several into one.

## `§` codes

`toLegacyString` writes text with `§` codes, and `MCText.parse` reads them:

```kotlin
val legacy = text.toLegacyString()
val parsed = MCText.parse("§cRed §lbold")
```

`toLegacyString` drops click and hover events, because there is no code for them. It also removes `§` from the text
itself, so a player can't colour their own message. Before you parse text you don't trust, call `FormattingCodes.strip`
on it.

Servers often send messages that have styles and still contain codes. `expandCodes` turns those codes into styles too:

```kotlin
val expanded = MCText.expandCodes(message)
```

`LegacyTextRenderer` has options for the output:

| Option | What it does |
| --- | --- |
| `hexColors` | `true` writes custom colours as `§x§r§r§g§g§b§b`, and `false` uses the nearest built-in colour. By default it depends on the Minecraft version that is running. |
| `stripSectionSigns` | `false` keeps `§` in the text itself |
| `resetEachRun` | `true` ends every part with `§r`, so text you add after it starts without a style |

```kotlin
val line = LegacyTextRenderer(resetEachRun = true).render(message)
```

If codes are written with another character, such as `&`, convert them first:

```kotlin
val codes = FormattingCodes.translateAlternateColorCodes('&', "&aGreen")
```
