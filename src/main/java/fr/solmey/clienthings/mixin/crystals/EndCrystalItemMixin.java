package fr.solmey.clienthings.mixin.crystals;

import fr.solmey.clienthings.config.JsonConfig;
import fr.solmey.clienthings.util.CrystalHandler;
import fr.solmey.clienthings.util.Entities;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EndCrystalItem.class)
public abstract class EndCrystalItemMixin {
    @Inject(method = "useOnBlock", at = @At("TAIL"), cancellable = true)
    private void useOnBlock(ItemUsageContext context, CallbackInfoReturnable<ActionResult> info) {
        if (JsonConfig.config.crystals.enabled && JsonConfig.shouldWork(JsonConfig.config.crystals.servers)) {
            World world = context.getWorld();
            if (!(world instanceof ClientWorld)) return;
            BlockPos blockPos = context.getBlockPos();
            BlockState blockState = world.getBlockState(blockPos);
            if (blockState.getBlock() != Blocks.OBSIDIAN && blockState.getBlock() != Blocks.BEDROCK) {
                return;
            } else {
                BlockPos blockPos2 = blockPos.up();
                if (!world.isAir(blockPos2)) {
                    return;
                } else {
                    double d = blockPos2.getX();
                    double e = blockPos2.getY();
                    double f = blockPos2.getZ();
                    List<Entity> list = new java.util.ArrayList<>();
                    world.getEntityLookup().forEachIntersects(new Box(d, e, f, d + 1.0, e + 2.0, f + 1.0), list::add);
                    boolean hasObstacle = false;
                    for (Entity entity : list) {
                        // Skip crystals that have been destroyed, are pending destruction or are
                        // temporarily hidden during rapid spam
                        if (entity instanceof EndCrystalEntity && (entity.isRemoved() || !entity.isAlive() || Entities.has(entity, Entities.TO_DESTROY) || CrystalHandler.isHidden(entity))) {
                            continue;
                        }
                        hasObstacle = true;
                        break;
                    }
                    if (hasObstacle) {
                        return;
                    } else {
                        EndCrystalEntity endCrystalEntity = new EndCrystalEntity(world, d + 0.5, e, f + 0.5);
                        endCrystalEntity.setShowBottom(false);
                        EndCrystalEntity initialEndCrystalEntity = new EndCrystalEntity(world, d + 0.5, e, f + 0.5);
                        initialEndCrystalEntity.setShowBottom(false);
                        int fakeId = Entities.getNextFakeId();
                        endCrystalEntity.setId(fakeId);
                        initialEndCrystalEntity.setId(fakeId);
                        ((ClientWorld)world).addEntity(fakeId, endCrystalEntity);
                        Entities.set(System.currentTimeMillis(), endCrystalEntity, initialEndCrystalEntity, Entities.FAKE);
                    }
                }
            }
        }
    }
}
