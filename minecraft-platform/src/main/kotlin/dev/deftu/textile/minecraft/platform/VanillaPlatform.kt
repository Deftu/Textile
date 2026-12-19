package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.MinecraftPlatform
import dev.deftu.textile.minecraft.ScoreTextContent

//? if >=1.20 {
import net.minecraft.locale.Language
//?} else {
/*import net.minecraft.locale.I18n
*///?}

internal object VanillaPlatform : MinecraftPlatform {
    //? if >=1.20 {
    override val hasHexColors: Boolean = true
    //?} else {
    /*override val hasHexColors: Boolean = false
    *///?}

    override val language: Any
        //? if >=1.20 {
        get() = Language.getInstance()
        //?} else {
        /*get() = I18n.getLoadTime()
        *///?}

    override fun translate(key: String, fallback: String?): String {
        //? if >=1.20 {
        val language = Language.getInstance()
        return if (fallback != null) language.getOrDefault(key, fallback) else language.getOrDefault(key)
        //?} else {
        /*return if (fallback != null && !I18n.hasTranslation(key)) fallback else I18n.translate(key)
        *///?}
    }

    override fun keybindName(action: String): String {
        return VanillaContents.keybind(action).string
    }

    override fun scoreValue(holder: String, objective: String): String {
        return VanillaContents.score(ScoreTextContent(holder, objective)).string
    }
}
