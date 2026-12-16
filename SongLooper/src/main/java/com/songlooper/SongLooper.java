package com.songlooper;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = "songlooper", name = "Song Looper", version = "1.0.0",
        acceptedMinecraftVersions = "[1.9]", clientSideOnly = true)
public class SongLooper {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientHandler());
        }
    }
}
