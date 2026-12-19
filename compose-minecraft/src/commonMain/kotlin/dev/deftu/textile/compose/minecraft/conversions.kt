package dev.deftu.textile.compose.minecraft

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.AnnotatedString
import dev.deftu.textile.StyleMapping
import dev.deftu.textile.Text
import dev.deftu.textile.compose.rememberAnnotatedString
import dev.deftu.textile.compose.toAnnotatedString

/** What [rememberMCAnnotatedString] uses. Provide your own once, around your whole UI. */
public val LocalMCComposeMapping: ProvidableCompositionLocal<StyleMapping> =
    staticCompositionLocalOf { MCComposeMapping.DEFAULT }

/** Like [rememberAnnotatedString], and also shows Minecraft styles, as [LocalMCComposeMapping] says. */
@Composable
public fun rememberMCAnnotatedString(text: Text): AnnotatedString {
    return rememberAnnotatedString(text, LocalMCComposeMapping.current)
}

/** Also converts again when one of [keys] changes, such as the game language. */
@Composable
public fun rememberMCAnnotatedString(text: Text, vararg keys: Any?): AnnotatedString {
    return rememberAnnotatedString(text, LocalMCComposeMapping.current, *keys)
}

/** Like [toAnnotatedString], and also shows Minecraft styles. For use outside of a composable. */
public fun Text.toMCAnnotatedString(mapping: StyleMapping = MCComposeMapping.DEFAULT): AnnotatedString {
    return mapStyles(mapping).toAnnotatedString()
}
