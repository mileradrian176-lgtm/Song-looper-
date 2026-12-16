package com.songlooper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

/**
 * Keeps playing Minecraft's own (C418) soundtrack in a loop while you are in a world.
 * Press the key (default J) to stop it, press again to start it.
 */
@SideOnly(Side.CLIENT)
public class ClientHandler {
    private final KeyBinding toggleKey = new KeyBinding("Toggle Song Looper", Keyboard.KEY_J, "Song Looper");
    private final SoundEvent music = new SoundEvent(new ResourceLocation("minecraft", "music.game"));

    private boolean enabled = true;
    private ISound current;
    private int cooldown = 0;
    private long tick = 0;
    private long startedAt = 0;
    private boolean inWorld = false;

    public ClientHandler() {
        ClientRegistry.registerKeyBinding(toggleKey);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!toggleKey.isPressed()) return;
        Minecraft mc = Minecraft.getMinecraft();
        enabled = !enabled;
        if (enabled) {
            cooldown = 0;
        } else {
            stopCurrent(mc);
        }
        if (mc.thePlayer != null) {
            mc.ingameGUI.setRecordPlaying("Song looper: " + (enabled ? "ON" : "OFF"), false);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tick++;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            stopCurrent(mc); // left the world
            inWorld = false;
            return;
        }
        if (!inWorld) { // just joined a world: silence leftover title-screen music so songs don't overlap
            inWorld = true;
            mc.getSoundHandler().stopSounds();
            current = null;
            cooldown = 20;
        }
        if (!enabled) return;

        SoundHandler handler = mc.getSoundHandler();
        // A new streaming sound can report "not playing" for a moment right after it starts, so give it
        // a few seconds before believing that. Otherwise a second song would start on top of the first.
        if (current != null && (handler.isSoundPlaying(current) || tick - startedAt < 100)) return;
        stopCurrent(mc);

        if (cooldown > 0) { // short pause between songs (also avoids spamming if music volume is 0)
            cooldown--;
            return;
        }
        ISound sound = PositionedSoundRecord.func_184370_a(music); // random track from the game soundtrack
        current = sound; // set before playing so we don't block our own sound below
        handler.playSound(sound);
        startedAt = tick;
        cooldown = 60;
    }

    /** While the looper is on and you are in a world, block the game's normal music so tracks don't overlap. */
    @SubscribeEvent
    public void onPlaySound(PlaySoundEvent event) {
        ISound sound = event.getSound();
        if (enabled && sound != null && sound != current
                && event.getName() != null && event.getName().startsWith("music.")
                && Minecraft.getMinecraft().theWorld != null) {
            event.setResultSound(null);
        }
    }

    private void stopCurrent(Minecraft mc) {
        if (current != null) {
            mc.getSoundHandler().stopSound(current);
            current = null;
        }
    }
}
