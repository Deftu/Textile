package dev.deftu.textile.minecraft

import kotlin.concurrent.Volatile

/** Looks up what depends on the running game. Textile's mod sets [current] when the game starts. */
public interface MinecraftPlatform {
    public companion object {
        @Volatile
        public var current: MinecraftPlatform = StandalonePlatform
    }

    /** Whether text can have any RGB colour, or only the sixteen in [TextColors]. */
    public val hasHexColors: Boolean

    /** Has to differ from the previous value after translations change, or cached ones stay in use. */
    public val language: Any

    public fun translate(key: String, fallback: String?): String

    /** The name of the key bound to [action], such as `key.jump`. */
    public fun keybindName(action: String): String

    /** Empty unless this side can look the score up. */
    public fun scoreValue(holder: String, objective: String): String
}
