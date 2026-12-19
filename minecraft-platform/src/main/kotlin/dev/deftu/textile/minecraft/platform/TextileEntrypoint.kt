package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.MinecraftPlatform

//? if forgelike {
/*import net.neoforged.fml.common.Mod
*///?} else {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

//? if forgelike {
/*@Mod("textile")
public class TextileEntrypoint {
    init {
*///?} else {
/** Runs before other mods start, since they may build text right away. */
public class TextileEntrypoint : PreLaunchEntrypoint {
    override fun onPreLaunch() {
//?}
        MinecraftPlatform.current = VanillaPlatform
    }
}
