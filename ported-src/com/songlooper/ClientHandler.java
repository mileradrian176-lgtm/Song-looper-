package com.songlooper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

/**
 * Loops Minecraft's own gameplay soundtrack. Press J to toggle it.
 */
@Mod.EventBusSubscriber(modid = "songlooper", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientHandler {
    private static KeyBinding toggleKey;
    private static ClientHandler instance;

    private boolean enabled = true;
    private ISound current;
    private int cooldown;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        DeferredWorkQueue.runLater(() -> {
            toggleKey = new KeyBinding("key.songlooper.toggle",
                    KeyConflictContext.IN_GAME, InputMappings.Type.KEYSYM,
                    GLFW.GLFW_KEY_J, "key.categories.songlooper");
            ClientRegistry.registerKeyBinding(toggleKey);
            instance = new ClientHandler();
            MinecraftForge.EVENT_BUS.register(instance);
        });
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (toggleKey == null || !toggleKey.isPressed()) return;
        Minecraft mc = Minecraft.getInstance();
        enabled = !enabled;
        if (enabled) {
            cooldown = 0;
        } else {
            stopCurrent(mc);
        }
        if (mc.player != null) {
            mc.player.sendStatusMessage(new StringTextComponent("Song looper: " + (enabled ? "ON" : "OFF")), true);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null || mc.player == null) {
            stopCurrent(mc);
            return;
        }
        if (!enabled) return;

        SoundHandler handler = mc.getSoundHandler();
        if (current != null && handler.isPlaying(current)) return;
        current = null;

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        current = SimpleSound.music(SoundEvents.MUSIC_GAME);
        handler.play(current);
        cooldown = 60;
    }

    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        ISound sound = event.getSound();
        Minecraft mc = Minecraft.getInstance();
        if (enabled && sound != null && sound != current
                && sound.getCategory() == SoundCategory.MUSIC
                && mc.world != null) {
            event.setResultSound(null);
        }
    }

    private void stopCurrent(Minecraft mc) {
        if (current != null) {
            mc.getSoundHandler().stop(current);
            current = null;
        }
    }
}
