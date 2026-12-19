# Compose

`textile-compose` turns text into an `AnnotatedString`, which you pass to `BasicText` or Material's `Text`.

```kotlin
@Composable
fun UpdateNotice() {
    val notice = remember {
        ComposeText {
            bold("Update ready. ")
            link("See what's new", "https://example.com/changelog")
        }
    }

    BasicText(rememberAnnotatedString(notice))
}
```

`rememberAnnotatedString` converts the text once, and again when you pass it different text. Outside a composable, call
`notice.toAnnotatedString()`.

Compose needs Google's Maven repository, so add `google()` to your repositories.

## What the builder has

`bold`, `italic`, `underlined`, `strikethrough`, `color`, `background`, `fontSize`, `fontWeight`, `fontStyle`,
`fontFamily`, `letterSpacing`, `baselineShift`, `shadow` and `link`. If you need something else, `spanStyle` accepts a
whole `SpanStyle`.

`link` accepts an address or a `LinkAnnotation`.

## Minecraft text

`textile-compose-minecraft` shows Minecraft text in Compose, for example in a mod's settings screen.

```kotlin
@Composable
fun ChatMessage(message: Text) {
    BasicText(rememberMCAnnotatedString(message))
}
```

It shows colours, bold, italic, underline, strikethrough and links. It leaves out obfuscated text, shadows, hover events
and insertions.

`http` and `https` links open in the browser, and other click events do nothing. To handle clicks yourself, change
colours or add fonts, create a mapping and provide it once around your UI:

```kotlin
val minecraftStyles = MCComposeMapping(
    color = { color -> Color(color.red, color.green, color.blue).copy(alpha = 0.9f) },
    font = { id -> if (id == "minecraft:uniform") uniformFont else null },
    onClick = { event -> handleClick(event) }
)

@Composable
fun Root() {
    CompositionLocalProvider(LocalMCComposeMapping provides minecraftStyles) {
        App()
    }
}
```

With `onClick` set, your function gets every click, including links. Be careful with text from a server, because it can
ask you to open any address or run any command. Create the mapping once, outside a composable.

Outside a composable, call `message.toMCAnnotatedString()`. If the text has `§` codes in it, call
[`MCText.expandCodes`](minecraft.md#-codes) first.

## Text that changes

The `remember` functions don't notice when you change a `MutableText`, or when the player switches language. Pass
something that does change as a key:

```kotlin
@Composable
fun ChatMessage(message: Text, language: String) {
    BasicText(rememberMCAnnotatedString(message, language))
}
```
