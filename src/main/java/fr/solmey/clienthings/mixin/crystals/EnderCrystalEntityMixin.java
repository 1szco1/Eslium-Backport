package fr.solmey.clienthings.mixin.crystals;

import fr.solmey.clienthings.util.CrystalHandler;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.EnderCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderCrystalEntity.class)
public abstract class EnderCrystalEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CrystalHandler.tryHit((EnderCrystalEntity) (Object) this, source, amount)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
