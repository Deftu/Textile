package dev.deftu.textile

public object TextLimits {
    /** Text often comes from a server or a user, and an unbounded tree would overflow the stack. */
    public const val MAX_DEPTH: Int = 512
}
