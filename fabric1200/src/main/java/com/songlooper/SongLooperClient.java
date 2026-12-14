package com.songlooper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Client-side port of the original Song Looper behavior. */
public final class SongLooperClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static boolean enabled = true;
    private static SoundInstance current;
    private static int cooldown;
    private static boolean wasInWorld;

    @Override public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.songlooper.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.songlooper"));
        ClientTickEvents.END_CLIENT_TICK.register(SongLooperClient::tick);
    }

    private static void tick(MinecraftClient client) {
        while (toggleKey.wasPressed()) {
            enabled = !enabled;
            if (enabled) {
                cooldown = 0;
                if (client.world != null) stopVanillaMusic(client);
            } else stopCurrent(client);
            if (client.player != null)
                client.player.sendMessage(Text.literal("Song looper: " + (enabled ? "ON" : "OFF")), true);
        }
        if (client.world == null || client.player == null) {
            wasInWorld = false;
            stopCurrent(client);
            return;
        }
        if (!enabled) { wasInWorld = true; return; }
        if (!wasInWorld) {
            wasInWorld = true;
            cooldown = 0;
            stopVanillaMusic(client);
        }
        client.getMusicTracker().stop();
        if (current != null && client.getSoundManager().isPlaying(current)) return;
        current = null;
        if (cooldown > 0) { cooldown--; return; }
        // In 1.20.0 this field is a RegistryEntry<SoundEvent>, so unwrap it.
        current = PositionedSoundInstance.music(SoundEvents.MUSIC_GAME.value());
        client.getSoundManager().play(current);
        cooldown = 60;
    }

    private static void stopVanillaMusic(MinecraftClient client) {
        client.getMusicTracker().stop();
        client.getSoundManager().stopSounds(null, SoundCategory.MUSIC);
    }

    private static void stopCurrent(MinecraftClient client) {
        if (current != null) {
            client.getSoundManager().stop(current);
            current = null;
        }
    }

    public static boolean shouldBlockMusic(SoundInstance sound) {
        MinecraftClient client = MinecraftClient.getInstance();
        return enabled && client.world != null && sound != null
                && sound != current && sound.getCategory() == SoundCategory.MUSIC;
    }
}
