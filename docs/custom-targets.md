# Adding your own target

This page adds HTML as an example. A target needs styles and a renderer. A builder is optional.

## Styles

A style is a key with a value. Put all keys of your target in one namespace, so that other renderers skip them.

```kotlin
object HtmlStyles {
    val BOLD = TextStyle.PropertyKey<Boolean>("html", "bold")
    val LINK = TextStyle.PropertyKey<String>("html", "link")

    fun bold() = TextStyle.of(TextStyle.Property(BOLD, true))

    fun link(url: String) = TextStyle.of(TextStyle.Property(LINK, url))
}
```

## Renderer

If your target puts something before and after styled text, describe that in a `StyleSyntax`:

```kotlin
object HtmlSyntax : StyleSyntax {
    override fun handles(key: TextStyle.PropertyKey<*>) = key.namespace == "html"

    override fun order(key: TextStyle.PropertyKey<*>) = if (key == HtmlStyles.LINK) 0 else 1

    override fun open(property: TextStyle.Property<*>) = when (property.key) {
        HtmlStyles.LINK -> "<a href=\"${encode(property.value.toString())}\">"
        HtmlStyles.BOLD -> "<b>".takeIf { property.value == true }
        else -> null
    }

    override fun close(property: TextStyle.Property<*>) = when (property.key) {
        HtmlStyles.LINK -> "</a>"
        HtmlStyles.BOLD -> "</b>".takeIf { property.value == true }
        else -> null
    }

    override fun escape(content: String, style: TextStyle) = encode(content)

    private fun encode(value: String): String {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace("\"", "&quot;")
    }
}
```

`order` sets the nesting, with lower numbers on the outside. `escape` gets all text before it is written. This example
does not check link addresses, so a real one should reject `javascript:` links.

Pass it to a `MarkupRenderer`:

```kotlin
val text = Text {
    +"Read the "
    append(HtmlStyles.link("https://example.com")) {
        +"new "
        "docs"(HtmlStyles.bold())
    }
    +" & relax"
}

val html = MarkupRenderer(HtmlSyntax, CollapseMode.DELTA).render(text)
```

```text
Read the <a href="https://example.com">new <b>docs</b></a> &amp; relax
```

`StyleSyntax` has more functions you can override:

- `linePrefix`, for formatting that belongs to a line, such as a Markdown quote.
- `isLiteral`, for styles that show markup as plain text, such as a code span.
- `interrupts`, for codes that turn off other styles as well.

### When to close a style

`CollapseMode` decides when the renderer closes a style:

- `SCOPED` closes every style after each piece of text, as in `<b>a</b><b><i>b</i></b>`.
- `DELTA` only writes what changes between two pieces, as in `<b>a<i>b</i></b>`.
- `AUTO` is the default. It uses `SCOPED` if the text has a style that can be closed, and `DELTA` if not.

### Other kinds of output

If your target doesn't put markers around text, implement `TextRenderer` and go through the pieces yourself. Each one has
its final style:

```kotlin
val upperCaseLinks = TextRenderer { text ->
    buildString {
        text.forEachRun { run ->
            append(if (HtmlStyles.LINK in run.style) run.content.uppercase() else run.content)
        }
    }
}
```

## Builder

Extend `AbstractTextBuilder` to get `+"text"`, `literal` and nested blocks, then add your own functions:

```kotlin
class HtmlTextBuilder(
    content: TextContent = TextContent.Empty,
    style: TextStyle = TextStyle.EMPTY
) : AbstractTextBuilder<HtmlTextBuilder>(content, style) {
    override fun self() = this

    override fun create(content: TextContent, style: TextStyle) = HtmlTextBuilder(content, style)

    fun bold(content: String) = literal(content, HtmlStyles.bold())

    fun bold(block: HtmlTextBuilder.() -> Unit) = append(HtmlStyles.bold(), block)
}

fun htmlText(block: HtmlTextBuilder.() -> Unit): Text = HtmlTextBuilder().apply(block).build()
```

## Content

Implement `TextContent` for text that is not a fixed string. This one shows how many players are online when you render
it:

```kotlin
class OnlinePlayers(private val count: () -> Int) : TextContent {
    override val type = TextContent.ContentType<OnlinePlayers>("online_players")

    override fun visit(visitor: StringVisitor.Plain) {
        visitor.visit(count().toString())
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        visitor.visit(count().toString(), style)
    }
}
```

```kotlin
val status = Text.literal("Online: ").append(Text.of(OnlinePlayers { players.size }))
```

- Set `isAtomic` to `true` if cutting the content in half would break it. `truncate` then leaves it out instead.
- Override `children` and `withChildren` if the content holds other text, so that `replace` and `findNode` reach it.
