# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Changed

- Works with older versions of Forge and NeoForge, such as Forge 47.1.3 and NeoForge 21.1.80. On NeoForge, Minecraft 26.1, 26.1.1 and 26.4 now work too.

## [1.0.0-rc.1] - 2026-12-22

### Added

- Support for Minecraft 26.2, 26.3 and 26.4 on Fabric and NeoForge.
- Support for Minecraft 26.1 on NeoForge. On Fabric, the build is now for the full 26.1 release instead of a snapshot.
- Support for Minecraft 1.8.9 on Ornithe.
- `MCText { }`, a builder for Minecraft text with colours, click and hover events, translations and keybinds.
- `hover`, `runCommand`, `suggestCommand`, `openUrl` and `copyToClipboard` on `MCTextStyle`.
- Insertion, font and shadow colour on `MCTextStyle` and `MCText`.
- Conversion to and from Adventure 4.17 and newer, with `asAdventure()`, `asTextile()` and `AdventureText`.
- `Text.replace`, `mapStyles`, `subText`, `truncate`, `findNode` and `forEachNode`. They also reach translation arguments.
- `MCText.expandCodes`, which turns `§` codes inside a message into styles.
- `resetEachRun` on `LegacyTextRenderer`, which ends every part with `§r`.
- `FormattedTextRewriter`, which changes text as the game draws it and keeps the style of every character. Needs Minecraft 1.20.1 or newer.
- `FormattedCharSequence.asTextile()` and `mapStyles`. Both need Minecraft 1.20.1 or newer.
- `MCAudience`, which shows chat messages, action bars and titles to a player or a whole server with `asAudience()`, or on the client with `ClientAudience`.
- `ClientChat`, which shows a chat line that you can change or remove later.
- `StyleMapping`, which turns the styles of one target into those of another.
- `textile-minecraft`, a library with Minecraft's colours, styles, translations and `§` codes that works without the game. The mod includes it.
- `textile-compose`, a library that turns text into an `AnnotatedString` for Compose Multiplatform.
- `textile-compose-minecraft`, a library that shows Minecraft text in Compose with its colours, styles and links.
- A new logo.

### Changed

- Textile is now licensed under AGPL-3.0-or-later instead of LGPL-3.0-or-later.
- The mod's artifacts are now named `textile-minecraft-platform-<version>-<loader>`, such as `textile-minecraft-platform-1.21.1-fabric`.
- Classes that need the game are now in the package `dev.deftu.textile.minecraft.platform`.
- `MCText.wrap` and `MCText.convert` are now `VanillaText.wrap` and `VanillaText.convert`. For colours and styles, use `VanillaColors` and `VanillaStyles`.
- `MCTextStyle` has one method per style: `bold()` turns it on, `bold(false)` turns it off and `bold(null)` inherits it. These replace `setBold`, `notBold` and the other `set`, `not`, `clear` and `colored` methods.
- `MCTextStyle.color(RED)` is now `MCTextStyle().color(RED)`, and `MCTextStyle.get` is now `MCTextStyle.from`.
- `TextColor` holds the character of its `§` code instead of a `ChatFormatting`, and `withFallback` takes another `TextColor`.
- `ClickEvent.OpenUrl` holds a string instead of a `URI`. Fonts are strings too, such as `minecraft:uniform`.
- `HoverEvent.ShowItem`, `HoverEvent.ShowEntity`, `ClickEvent.ShowDialog` and `ClickEvent.Custom` moved to `PlatformHoverEvent` and `PlatformClickEvent`.
- `ClickEvents.wrap` and `HoverEvents.wrap` keep an event they can't read as `PlatformClickEvent.Vanilla` or `PlatformHoverEvent.Vanilla`.
- `EntityTooltipInfo.name` and the payload of a custom click event are nullable instead of an `Optional`.
- `Text.isEmpty` is a function.
- `Text.withStyle` and `Text.withoutStyle` also change translation arguments.
- In `MCText.parse`, colour codes keep the click event, hover event, insertion and font of the base style, and `§r` goes back to the base style.
- Entity tooltips on 1.8.9 contain the entity's type name instead of its numeric ID.

### Removed

- Builds for 1.12.2, 1.16.5 to 1.20.6 (except 1.20.1) and 1.21.2 to 1.21.10. You can still download earlier releases for those versions.
- Forge and Legacy Fabric builds for 1.8.9. Use the Ornithe build.

### Fixed

- The JVM, JavaScript and native artifacts of `textile-ansi` and `textile-discord` were published without `textile-` in their names, such as `ansi-jvm`.
- Converting a Minecraft component lost its insertion, font and shadow colour.
- Converting a Minecraft component dropped `false` styles, such as a part that is not bold inside a bold message.
- Converting to a Minecraft component on 1.8.9 dropped fallback text.
- Converting an item tooltip on 26.1 and newer dropped the item's count and components.
- Converting a message with content Textile doesn't recognise repeated the text after it.
- Converting a chat message with a broken link or tooltip crashed.
- Hover text nested thousands of levels deep overflowed the stack.
- Translations crashed on a 1.8.9 dedicated server.
- Custom colours with a fallback used the fallback on versions that support custom colours.
- Scoreboard values in 1.8.9 chat messages went missing, and scores for `@s` did not work on 1.21.2 and newer.
