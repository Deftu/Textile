package dev.deftu.textile.minecraft.platform.adventure

import net.kyori.adventure.text.format.ShadowColor
import net.kyori.adventure.text.format.Style

/** Adventure has shadow colours since 4.18. */
internal object AdventureShadows {
    private val isSupported = try {
        Class.forName("net.kyori.adventure.text.format.ShadowColor")
        true
    } catch (_: ClassNotFoundException) {
        false
    }

    fun read(style: Style): Int? {
        return if (isSupported) style.shadowColor()?.value() else null
    }

    fun write(builder: Style.Builder, argb: Int) {
        if (isSupported) {
            builder.shadowColor(ShadowColor.shadowColor(argb))
        }
    }
}
