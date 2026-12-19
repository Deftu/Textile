# Terminals

`textile-ansi` renders text with ANSI escape codes.

```kotlin
val status = AnsiText {
    literal("error") {
        bold()
        foreground(0xFF5555)
    }
    +": could not read "
    hyperlink("config.json", "file:///etc/app/config.json")
}

println(AnsiText.render(status))
```

The builder has `bold`, `dim`, `italic`, `underlined`, `blinking`, `inverse`, `hidden`, `strikethrough`,
`foreground(rgb)`, `background(rgb)` and `hyperlink(content, url)`. Colours are `0xRRGGBB`.

## Colour support

`render` uses 24-bit colour unless you pass a `ColorLevel`. `COLOR_256` and `COLOR_16` turn each colour into a similar one
from that palette. `NONE` writes no escape codes.

`ColorLevel.fromEnvironment` picks a level from the usual environment variables. Kotlin Multiplatform has no shared way
to read them, so you pass them in:

```kotlin
val colorLevel = ColorLevel.fromEnvironment(
    noColor = System.getenv("NO_COLOR"),
    forceColor = System.getenv("FORCE_COLOR"),
    term = System.getenv("TERM"),
    colorTerm = System.getenv("COLORTERM")
)

println(AnsiText.render(status, colorLevel))
```

It does not know whether your output goes to a file or a pipe. Pass `ColorLevel.NONE` yourself in that case.

## Text you did not write

A log line or file name can contain escape codes that clear the screen or change the window title. `render` removes
control characters from the text and keeps newlines and tabs. `AnsiText.sanitize` does the same for a plain string.

`AnsiText.strip` removes escape codes from a string that is already rendered, for example to measure its width.
