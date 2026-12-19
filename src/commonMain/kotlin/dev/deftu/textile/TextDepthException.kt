package dev.deftu.textile

public class TextDepthException(
    public val depth: Int
) : IllegalStateException("Text nested deeper than ${TextLimits.MAX_DEPTH} levels (reached $depth)")
