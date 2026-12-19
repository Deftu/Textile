package dev.deftu.textile.minecraft

internal object StandalonePlatform : MinecraftPlatform {
    override val hasHexColors: Boolean
        get() = true

    override val language: Any
        get() = this

    override fun translate(key: String, fallback: String?): String {
        return fallback ?: key
    }

    override fun keybindName(action: String): String {
        return action
    }

    override fun scoreValue(holder: String, objective: String): String {
        return ""
    }
}
