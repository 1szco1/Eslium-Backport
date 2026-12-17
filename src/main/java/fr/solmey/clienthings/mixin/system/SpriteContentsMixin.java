package fr.solmey.clienthings.mixin.system;

import fr.solmey.clienthings.config.JsonConfig;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.SpriteContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SpriteContents.class, priority = 990)
public class SpriteContentsMixin {
    @Shadow @Final private int width;
    @Shadow @Final private int height;

    @Redirect(method = "upload(IIII[Lnet/minecraft/client/texture/NativeImage;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImage;upload(IIIIIIIZZ)V"), require = 0)
    private void eslium$skipInvalidMip(NativeImage image, int level, int offsetX, int offsetY, int unpackSkipPixels, int unpackSkipRows, int width, int height, boolean blur, boolean clamp) {
        if (JsonConfig.config != null && Boolean.TRUE.equals(JsonConfig.config.mipmapFix)) {
            if ((this.width >> level) <= 0 || (this.height >> level) <= 0) return;
        }
        image.upload(level, offsetX, offsetY, unpackSkipPixels, unpackSkipRows, width, height, blur, clamp);
    }
}
