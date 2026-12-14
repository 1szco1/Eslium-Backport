package net.solmey.eslium.mixin.tools;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.solmey.eslium.config.ConfigManager;

// 26.x made tool block changes data driven, so one hook on Item.useOn covers axe, shovel and hoe.
@Mixin(Item.class)
public class ToolUseOnMixin {
    @Inject(method = "useOn", at = @At("TAIL"))
    private void eslium$useOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() != InteractionResult.SUCCESS) return;
        if (!(context.getLevel() instanceof ClientLevel clientLevel)) return;
        if (ConfigManager.getConfig() == null || !ConfigManager.getConfig().tools.enabled) return;
        if (!ConfigManager.shouldWork(ConfigManager.getConfig().tools.servers)) return;

        ItemStack stack = context.getItemInHand();
        Holder<BlockTransformer> holder = stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (holder == null) return;

        BlockPos pos = context.getClickedPos();
        for (BlockTransformer.BlockTransformData data : ((BlockTransformerAccessor) (Object) holder.value()).eslium$transforms()) {
            if (data.disallowedFaces().contains(context.getClickedFace())) continue;
            BlockState state = data.blockStateProvider().value().getOptionalState(clientLevel, clientLevel.getRandom(), pos);
            if (state == null) continue;
            BlockState updated = data.updateFromNeighbors() ? Block.updateFromNeighbourShapes(state, clientLevel, pos) : state;
            clientLevel.setBlock(pos, updated, 3);
            return;
        }
    }
}
