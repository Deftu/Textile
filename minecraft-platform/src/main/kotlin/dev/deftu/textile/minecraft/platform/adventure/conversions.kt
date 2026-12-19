package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.Text
import net.kyori.adventure.text.Component

//? if >=1.20.5
import net.minecraft.core.HolderLookup

public fun Component.asTextile(): Text {
    return AdventureText.wrap(this)
}

public fun Text.asAdventure(): Component {
    return AdventureText.convert(this)
}

//? if >=1.20.5 {
public fun Component.asTextile(registries: HolderLookup.Provider): Text {
    return AdventureText.wrap(this, registries)
}

public fun Text.asAdventure(registries: HolderLookup.Provider): Component {
    return AdventureText.convert(this, registries)
}
//?}
