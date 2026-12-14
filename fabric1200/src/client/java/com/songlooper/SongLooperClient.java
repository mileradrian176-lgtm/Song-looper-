package com.songlooper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SongLooperClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean enabled = true;
    private static SoundInstance current;
    private static int cooldown = 0;

    @Override public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.songlooper.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.songlooper"));
        ClientTickEvents.END_CLIENT_TICK.register(SongLooperClient::tick);
    }

    private static void tick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (enabled) cooldown = 0;
            else stop(client);
            if (client.player != null) client.player.sendMessage(
                    Text.literal("Song looper: " + (enabled ? "ON" : "OFF")), true);
        }
        if (client.world == null || client.player == null) {
            stop(client);
            return;
        }
        if (!enabled) return;

        // Keep vanilla's music scheduler from starting a second track.
        client.getMusicTracker().stop();
        if (current != null && client.getSoundManager().isPlaying(current)) return;
        current = null;
        if (cooldown > 0) { cooldown--; return; }
        current = PositionedSoundInstance.music(SoundEvents.MUSIC_GAME);
        client.getSoundManager().play(current);
        cooldown = 60;
    }

    private static void stop(MinecraftClient client) {
        if (current != null) {
            client.getSoundManager().stop(current);
            current = null;
        }
    }
}
