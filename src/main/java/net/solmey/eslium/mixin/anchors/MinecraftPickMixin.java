package net.solmey.eslium.mixin.anchors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.solmey.eslium.util.AnchorHandler;

// 26.x moved the crosshair pick from GameRenderer to Minecraft.
@Mixin(Minecraft.class)
public class MinecraftPickMixin {

    @Inject(method = "pick", at = @At("TAIL"))
    private void eslium$pick(float partialTicks, CallbackInfo ci) {
        AnchorHandler.handleReInteract(Minecraft.getInstance(), partialTicks);
    }
}
