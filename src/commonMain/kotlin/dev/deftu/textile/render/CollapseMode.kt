package dev.deftu.textile.render

/** How a [MarkupRenderer] turns styles off again. */
public enum class CollapseMode {
    /** [SCOPED] when the text has a style that can be closed, [DELTA] otherwise. */
    AUTO,

    /** Every run closes what it opened: `<b>a</b><b><i>b</i></b>`. */
    SCOPED,

    /** Codes are only written when the style changes: `<b>a<i>b</i></b>`. */
    DELTA
}
