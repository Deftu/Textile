//? if >=1.20 {
package dev.deftu.textile.minecraft.platform

/**
 * Decides what drawn text should say instead.
 *
 * Called for every piece of text on screen, every frame. Return the same [TextReplacement] for the
 * same text so that [FormattedTextRewriter] can reuse what it built from it.
 */
public fun interface TextReplacer {
    /**
     * @param text only valid during this call, because its buffer is reused.
     * @return `null` to keep the text as it is.
     */
    public fun replace(text: CharSequence): TextReplacement?
}
//?}
