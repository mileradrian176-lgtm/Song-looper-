package com.songlooper.mixin;
import com.songlooper.SongLooperClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundSystem.class)
public abstract class SoundSystemMixin {
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;I)V",
            at = @At("HEAD"), cancellable = true)
    private void songlooper$blockOtherMusic(SoundInstance sound, int delay, CallbackInfo callback) {
        if (SongLooperClient.shouldBlockMusic(sound)) callback.cancel();
    }
}
