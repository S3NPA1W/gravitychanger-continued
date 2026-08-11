package me.andrew.gravitychanger.mixin.client;

import me.andrew.gravitychanger.accessor.EntityAccessor;
import me.andrew.gravitychanger.accessor.RotatableEntityAccessor;
import me.andrew.gravitychanger.util.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Shadow @Final private MinecraftClient client;

    private Direction gravitychanger$respawnGravityDirection = Direction.DOWN;
    private float gravitychanger$respawnYaw;
    private float gravitychanger$respawnPitch;

    @Inject(
            method = "onPlayerRespawn",
            at = @At("HEAD")
    )
    private void inject_onPlayerRespawn_head(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        if(this.client.player == null) {
            this.gravitychanger$respawnGravityDirection = Direction.DOWN;
            this.gravitychanger$respawnYaw = 0.0F;
            this.gravitychanger$respawnPitch = 0.0F;
            return;
        }

        this.gravitychanger$respawnGravityDirection = ((RotatableEntityAccessor) this.client.player).gravitychanger$getGravityDirection();
        this.gravitychanger$respawnYaw = this.client.player.getYaw();
        this.gravitychanger$respawnPitch = this.client.player.getPitch();
    }

    @Inject(
            method = "onPlayerRespawn",
            at = @At("TAIL")
    )
    private void inject_onPlayerRespawn_tail(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
        ClientPlayerEntity player = this.client.player;
        if(player == null || this.gravitychanger$respawnGravityDirection == Direction.DOWN) {
            return;
        }

        Direction gravityDirection = ((RotatableEntityAccessor) player).gravitychanger$getGravityDirection();
        if(gravityDirection != Direction.DOWN) {
            return;
        }

        Vec2f worldAngles = RotationUtil.rotPlayerToWorld(this.gravitychanger$respawnYaw, this.gravitychanger$respawnPitch, this.gravitychanger$respawnGravityDirection);
        float newYaw = worldAngles.x;
        float newPitch = worldAngles.y;

        player.setYaw(newYaw);
        player.prevYaw = newYaw;
        player.setPitch(newPitch);
        player.prevPitch = newPitch;
        player.headYaw = newYaw;
        player.prevHeadYaw = newYaw;
        player.bodyYaw = newYaw;
        player.prevBodyYaw = newYaw;
    }

    @Redirect(
            method = "onGameStateChange",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getEyeY()D",
                    ordinal = 0
            )
    )
    private double redirect_onGameStateChange_getEyeY_0(PlayerEntity playerEntity) {
        Direction gravityDirection = ((EntityAccessor) playerEntity).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return playerEntity.getEyeY();
        }

        return playerEntity.getEyePos().y;
    }

    @Redirect(
            method = "onGameStateChange",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getX()D",
                    ordinal = 0
            )
    )
    private double redirect_onGameStateChange_getX_0(PlayerEntity playerEntity) {
        Direction gravityDirection = ((EntityAccessor) playerEntity).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return playerEntity.getX();
        }

        return playerEntity.getEyePos().x;
    }

    @Redirect(
            method = "onGameStateChange",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;getZ()D",
                    ordinal = 0
            )
    )
    private double redirect_onGameStateChange_getZ_0(PlayerEntity playerEntity) {
        Direction gravityDirection = ((EntityAccessor) playerEntity).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return playerEntity.getZ();
        }

        return playerEntity.getEyePos().z;
    }

    @Redirect(
            method = "onExplosion",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/Vec3d;add(DDD)Lnet/minecraft/util/math/Vec3d;",
                    ordinal = 0
            )
    )
    private Vec3d redirect_onExplosion_add_0(Vec3d vec3d, double x, double y, double z) {
        Direction gravityDirection = ((EntityAccessor) this.client.player).gravitychanger$getAppliedGravityDirection();
        if(gravityDirection == Direction.DOWN) {
            return vec3d.add(x, y, z);
        }

        return vec3d.add(RotationUtil.vecWorldToPlayer(x, y, z, gravityDirection));
    }
}
