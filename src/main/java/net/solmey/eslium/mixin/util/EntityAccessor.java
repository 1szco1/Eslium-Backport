package net.solmey.eslium.mixin.util;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public interface EntityAccessor {
    @Accessor("removalReason")
    void eslium$setRemovalReason(Entity.RemovalReason reason);
}
