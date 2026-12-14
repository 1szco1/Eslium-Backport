package net.solmey.eslium.mixin.tools;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.core.component.BlockTransformer;

@Mixin(BlockTransformer.class)
public interface BlockTransformerAccessor {
    @Accessor("transforms")
    List<BlockTransformer.BlockTransformData> eslium$transforms();
}
