package com.songlooper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = SongLooper.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientHandler {
    private static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "key.songlooper.toggle", GLFW.GLFW_KEY_J, "key.categories.misc");
    private static boolean enabled = true;
    private static SoundInstance current;
    private static int cooldown;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(TOGGLE_KEY);
            MinecraftForge.EVENT_BUS.register(new ClientHandler());
        });
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        while (TOGGLE_KEY.consumeClick()) {
            enabled = !enabled;
            if (enabled) {
                cooldown = 0;
                client.getMusicManager().stopPlaying();
            } else stopCurrent(client);
            if (client.player != null)
                client.player.displayClientMessage(
                        new TextComponent("Song looper: " + (enabled ? "ON" : "OFF")), true);
        }
        if (client.level == null || client.player == null) {
            stopCurrent(client);
            return;
        }
        if (!enabled) return;
        client.getMusicManager().stopPlaying();
        if (current != null && client.getSoundManager().isActive(current)) return;
        current = null;
        if (cooldown > 0) { cooldown--; return; }
        current = SimpleSoundInstance.forMusic(SoundEvents.MUSIC_GAME);
        client.getSoundManager().play(current);
        cooldown = 60;
    }

    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (enabled && sound != null && sound != current
                && sound.getSource() == SoundSource.MUSIC && Minecraft.getInstance().level != null) {
            event.setResultSound(null);
        }
    }

    private static void stopCurrent(Minecraft client) {
        if (current != null) {
            client.getSoundManager().stop(current);
            current = null;
        }
    }
}
