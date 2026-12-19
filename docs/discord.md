# Discord

`textile-discord` builds messages in Discord's Markdown. The result is a string, so it works with any Discord library.

```kotlin
val event = DiscordText {
    heading(3, "Game night")
    +"\n"
    +"Hosted by "
    user(userId)
    +", starts "
    timestamp(startsAt, TimestampFormat.RELATIVE)
    +"\n"
    subtext("Times are shown in your time zone.")
}

val content = DiscordText.render(event)
```

```text
### Game night
Hosted by <@1234>, starts <t:1776702000:R>
-# Times are shown in your time zone.
```

## What the builder has

| Kind | Functions |
| --- | --- |
| Styles | `bold`, `italic`, `underlined`, `strikethrough`, `spoiler`, `inlineCode`, `quoteLine`, `quoteBlock`, `subtext` |
| Blocks | `heading(level, content)`, `codeBlock(content, language)` |
| Links | `hyperlink(content, url)`, `url(url)` |
| Mentions | `user`, `role`, `channel`, `slashCommand(name, id)` |
| Other | `emoji(name, id, animated)`, `timestamp(epochSeconds, format)`, `markup(markdown)` |

IDs can be a `Long` or a `String`. An invalid ID, emoji name or command name throws an `IllegalArgumentException`.

`quoteLine` starts every line with `>`. `quoteBlock` uses `>>>`, which quotes the rest of the message.

## Text from users

`render` escapes Markdown in plain text and breaks up mentions with an invisible character, so you don't have to escape
names or messages yourself:

```kotlin
val content = DiscordText.render(DiscordText { +"Welcome, "; bold(name) })
```

If the name is `@everyone *hi*`, people see exactly that and nobody is pinged.

You can skip escaping for text you wrote yourself:

- `markup("...")` writes one piece of Markdown as it is.
- `DiscordText.render(text, escapeContent = false)` escapes nothing.

In a string template, escape single values with `escapeDiscord()`:

```kotlin
val line = "**${name.escapeDiscord()}** joined the server"
```

If a user picks the language of a code block, use `CodeBlock.orPlain(language)`. It drops an invalid language, where
`CodeBlock(language)` throws.

## Message length

Discord allows 2000 characters in a message, and the Markdown counts too.

```kotlin
val preview = DiscordText.truncate(text, limit = 100)
val messages = DiscordText.chunk(text)
```

- `truncate` returns one message and adds an ellipsis if it had to cut.
- `chunk` returns as many messages as it needs.

Both count the Markdown, close styles at the cut and never split a mention. `chunk` also accepts a string of Markdown.
