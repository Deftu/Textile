package dev.deftu.textile

/** A non-empty slice of text with the style it ends up with after inheritance. */
public data class TextRun(
    public val content: String,
    public val style: TextStyle
) {
    override fun toString(): String {
        return if (style.isEmpty()) "\"$content\"" else "\"$content\" $style"
    }
}
