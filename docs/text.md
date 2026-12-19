# Working with text

Everything on this page is in the core `textile` module, so it works with every target. The examples use Minecraft
styles.

## How text is stored

A `Text` is a tree. Each node has:

- `content`, which is usually a string. It can also be a translation, a key binding or a Discord mention.
- `style`, a `TextStyle`.
- `siblings`, the nodes that come after it.

Siblings inherit the style of the node they belong to. A style they set themselves wins.

```kotlin
val message = Text.literal("Hello, ", MCTextStyle().color(TextColors.GRAY))
    .append(Text.literal("world", MCTextStyle().bold()))
```

Here "world" is grey and bold.

`Text` itself is read-only. The builders and functions such as `Text.literal` return a `MutableText`, which you can
change. Appending does not copy, so call `deepCopy()` before you change text that is already part of another message.

## Building without a block

The builder blocks need Kotlin. From Java, or for short messages, use the functions on `Text`:

```java
MutableText message = Text.literal("Hello, ")
    .append(Text.literal("world", new MCTextStyle().color(TextColors.RED).bold()))
    .append("!");
```

`Text.join` puts a separator between parts, and `Text.concat` puts them together without one:

```kotlin
val names = Text.join(", ", players.map { player -> Text.literal(player) })
```

## Styles

The style classes are `AnsiTextStyle`, `DiscordTextStyle`, `ComposeTextStyle` and `MCTextStyle`. Every method returns a
new style.

| Call | Result |
| --- | --- |
| `bold()` or `bold(true)` | Bold |
| `bold(false)` | Not bold, even if the parent is |
| `bold(null)` | Same as the parent. This is the default. |

To read a style, go through the same class:

```kotlin
val isBold = MCTextStyle.from(text.style).isBold
```

A `TextStyle` can hold styles for several targets at once. Each renderer uses its own and skips the rest. To turn the
styles of one target into those of another, see [Mapping styles between targets](style-mapping.md).

## Changing text

These functions return the changed text and leave the original alone.

| Function | What it does |
| --- | --- |
| `withStyle(style)` | Applies a style over every node |
| `withoutStyle()` | Removes every style |
| `mapStyles { }` | Changes the style of every node |
| `replace(target, replacement)` | Replaces a string or the matches of a `Regex` |
| `subText(start, end)` | Takes a range of characters |
| `truncate(limit)` | Cuts text that is too long and adds an ellipsis |

They also reach text inside other content, such as the player name in a translated chat message.

A replacement takes the style of the text it replaces:

```kotlin
val renamed = text.replace("Steve", Text.literal("Alex"))
```

With a `Regex`, you decide for each match. Return `null` to keep it as it is:

```kotlin
val withLinks = text.replace(Regex("https?://\\S+")) { match ->
    Text.literal(match.value, MCTextStyle().underlined().openUrl(match.value))
}
```

A match has to be inside one node. If the "S" of "Steve" is a node of its own, `replace("Steve", ...)` does not find the
name.

`replace` and `mapStyles` return the same object if nothing changed. Otherwise the result shares its unchanged parts
with the original, so don't modify the original afterwards.

## Searching

`findNode` returns the first node that matches, and `forEachNode` visits all of them:

```kotlin
val link = text.findNode { node -> MCTextStyle.from(node.style).clickEvent is ClickEvent.OpenUrl }
```

Both visit a node first, then the text inside its content, then its siblings.

## Reading the result

`text.string` is the text without styles. `runs()` splits it into pieces and gives each one its final style, including
what it inherits:

```kotlin
for (run in text.runs()) {
    println("${run.content} has ${run.style}")
}
```

`forEachRun` does the same without building a list.

## Very deep text

Text from a server or a user can be nested deep enough to overflow the stack. Functions that walk the tree stop at 512
levels (`TextLimits.MAX_DEPTH`) and throw a `TextDepthException`. `equals` and `hashCode` have no such check, so call
`deepCopy()` on text you don't trust before you compare it or use it as a map key.
