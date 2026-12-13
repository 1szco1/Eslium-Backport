package fr.solmey.clienthings.mixin.weapons.crossbow;

import fr.solmey.clienthings.config.JsonConfig;
import fr.solmey.clienthings.util.Entities;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {
    @Inject(method = "shootAll", at = @At("HEAD"))
    private static void shoot(World world, LivingEntity shooter, Hand hand, ItemStack crossbow, float speed, float divergence, LivingEntity target, CallbackInfo ci) {
        if (JsonConfig.config.combat.enabled && JsonConfig.shouldWork(JsonConfig.config.combat.servers)) {
            if (world instanceof ClientWorld && shooter instanceof net.minecraft.entity.player.PlayerEntity) {
                net.minecraft.entity.player.PlayerEntity player = (net.minecraft.entity.player.PlayerEntity) shooter;

                ChargedProjectilesComponent charged = crossbow.get(DataComponentTypes.CHARGED_PROJECTILES);
                boolean firework = charged != null && charged.contains(Items.FIREWORK_ROCKET);

                ProjectileEntity proj;
                if (firework) {
                    ItemStack projectile = charged.getProjectiles().isEmpty()
                            ? new ItemStack(Items.FIREWORK_ROCKET)
                            : charged.getProjectiles().get(0);
                    proj = new FireworkRocketEntity(world, projectile, player);
                } else {
                    ArrowEntity arrow = new ArrowEntity(world, player, new ItemStack(Items.ARROW), crossbow);
                    arrow.setDamage(2.0);
                    proj = arrow;
                }

                proj.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, speed, divergence);

                int fakeId = Entities.getNextFakeId();
                proj.setId(fakeId);
                ((ClientWorld) world).addEntity(proj);
                Entities.set(System.currentTimeMillis(), proj, proj, Entities.FAKE);
            }
        }
    }
}
