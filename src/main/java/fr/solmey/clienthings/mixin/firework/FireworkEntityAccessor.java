package fr.solmey.clienthings.mixin.firework;

import net.minecraft.entity.FireworkEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FireworkEntity.class)
public interface FireworkEntityAccessor {
    @Accessor("shooter")
    void setShooter(net.minecraft.entity.LivingEntity shooter);

    @Accessor("shooter")
    net.minecraft.entity.LivingEntity getShooter();
}
