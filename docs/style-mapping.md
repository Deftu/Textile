# Mapping styles between targets

Bold in Minecraft and bold on Discord are separate styles. If you render Minecraft text with `DiscordText.render`, you get
the words without any formatting.

A `StyleMapping` says what the styles of one target become in another:

```kotlin
val minecraftToDiscord = StyleMapping {
    map(MCTextStyleProperties.BOLD_KEY, DiscordTextStyleProperties.BOLD_KEY)
    map(MCTextStyleProperties.ITALIC_KEY, DiscordTextStyleProperties.ITALIC_KEY)
    map(MCTextStyleProperties.OBFUSCATED_KEY, DiscordTextStyleProperties.SPOILER_KEY)
    map(MCTextStyleProperties.CLICK_EVENT_KEY) { event ->
        (event as? ClickEvent.OpenUrl)?.let { link -> DiscordTextStyleProperties.hyperlink(link.url) }
    }
}

val markdown = DiscordText.render(message.mapStyles(minecraftToDiscord))
```

Textile only includes one mapping, [from Minecraft to Compose](compose.md#minecraft-text). You write the others, since
only you know whether obfuscated text should become a spoiler.

## How mapping works

- `map(from, to)` moves the value over. Both keys need the same type of value.
- `map(from) { value -> }` lets you build the new style. Return `null` to drop it.
- Styles you don't map stay in the text.
- If the text already has a style for the new target, that one wins over the mapped one.
- You can map the same key more than once to set several styles.

The keys are in `AnsiTextStyleProperties`, `DiscordTextStyleProperties`, `ComposeTextStyleProperties` and
`MCTextStyleProperties`. These also have a function for every style, such as `DiscordTextStyleProperties.hyperlink(url)`.
