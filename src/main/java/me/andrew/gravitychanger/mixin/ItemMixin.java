package me.andrew.gravitychanger.mixin;

import me.andrew.gravitychanger.accessor.EntityAccessor;
import me.andrew.gravitychanger.util.RotationUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Redirect(
            method = "raycast",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getPitch()F",
                    ordinal = 0
            )
    )
    private static float redirect_raycast_getPitch_0(PlayerEntity playerEntity, World world, PlayerEntity player, RaycastContext.FluidHandling fluidHandling) {
        Direction gravityDirection = ((EntityAccessor) playerEntity).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return playerEntity.getPitch();
        }

        Vec2f worldRot = RotationUtil.rotPlayerToWorld(playerEntity.getYaw(), playerEntity.getPitch(), gravityDirection);
        return worldRot.y;
    }

    @Redirect(
            method = "raycast",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getYaw()F",
                    ordinal = 0
            )
    )
    private static float redirect_raycast_getYaw_0(PlayerEntity playerEntity, World world, PlayerEntity player, RaycastContext.FluidHandling fluidHandling) {
        Direction gravityDirection = ((EntityAccessor) playerEntity).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return playerEntity.getYaw();
        }

        Vec2f worldRot = RotationUtil.rotPlayerToWorld(playerEntity.getYaw(), playerEntity.getPitch(), gravityDirection);
        return worldRot.x;
    }

    @Redirect(
            method = "raycast",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;",
                    ordinal = 0
            )
    )
    private static Vec3d redirect_raycast_add_0(Vec3d vec3d, double x, double y, double z, World world, PlayerEntity player, RaycastContext.FluidHandling fluidHandling) {
        Direction gravityDirection = ((EntityAccessor) player).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return vec3d.add(x, y, z);
        }

        // Entity#getRotationVector is already converted into world space for rotated gravity,
        // so the raycast offset must be applied directly instead of being rotated a second time.
        return vec3d.add(x, y, z);
    }
}
