package net.solmey.eslium.mixin.system;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.solmey.eslium.config.ConfigManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SpriteContents.class, priority = 990)
public class SpriteContentsMixin {
    @Shadow @Final private int width;
    @Shadow @Final private int height;

    @Redirect(method = "upload(IIII[Lcom/mojang/blaze3d/platform/NativeImage;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;upload(IIIIIIIZZ)V"), require = 0)
    private void eslium$skipInvalidMip(NativeImage image, int level, int offsetX, int offsetY, int unpackSkipPixels, int unpackSkipRows, int width, int height, boolean blur, boolean clamp) {
        if (ConfigManager.getConfig() != null && ConfigManager.getConfig().mipmapFix) {
            if ((this.width >> level) <= 0 || (this.height >> level) <= 0) return;
        }
        image.upload(level, offsetX, offsetY, unpackSkipPixels, unpackSkipRows, width, height, blur, clamp);
    }
}
