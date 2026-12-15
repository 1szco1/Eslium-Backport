package net.solmey.eslium.mixin.system;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.solmey.eslium.config.ConfigManager;
import net.solmey.eslium.util.DoubleSuppressor;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void eslium$play(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (ConfigManager.getConfig() != null && ConfigManager.getConfig().suppressDoubles
                && DoubleSuppressor.isDuplicate(sound)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }

    @Inject(method = "playDelayed", at = @At("HEAD"), cancellable = true)
    private void eslium$playDelayed(SoundInstance sound, int delay, CallbackInfo ci) {
        if (ConfigManager.getConfig() != null && ConfigManager.getConfig().suppressDoubles
                && DoubleSuppressor.isDuplicate(sound)) {
            ci.cancel();
        }
    }
}
