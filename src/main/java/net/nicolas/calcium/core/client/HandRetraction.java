package net.nicolas.calcium.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class HandRetraction {

    private static final double REACH = 0.9;
    private static final double TOUCH = 0.3;
    private static final double SIDE = 0.3;
    private static final double DROP = 0.25;
    private static final float MAX_LOWERING = 0.3F;
    private static final float APPROACH = 0.5F;
    private static final float RETURN = 0.2F;

    private HandRetraction() {
    }

    public static float[] targets(LocalPlayer player) {
        float[] targets = new float[2];
        if (!CalciumConfig.handRetraction() || !Minecraft.getInstance().options.getCameraType().isFirstPerson() || player.isSpectator()) {
            return targets;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        double yaw = Math.toRadians(player.getYRot());
        Vec3 right = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw));
        Vec3 end = eye.add(look.scale(REACH));
        List<Entity> entities = player.level().getEntities(player, new AABB(eye, end).inflate(SIDE + 0.1), entity -> entity.isPickable() && !player.isPassengerOfSameVehicle(entity));
        boolean mainIsRight = player.getMainArm() == HumanoidArm.RIGHT;

        for (int hand = 0; hand < 2; hand++) {
            boolean isRight = (hand == 0) == mainIsRight;
            Vec3 from = eye.add(right.scale(isRight ? SIDE : -SIDE)).add(0.0, -DROP, 0.0);
            Vec3 to = from.add(look.scale(REACH));
            double distance = REACH;

            var hit = player.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hit.getType() != HitResult.Type.MISS) {
                distance = hit.getLocation().distanceTo(from);
            }
            for (Entity entity : entities) {
                var clipped = entity.getBoundingBox().inflate(entity.getPickRadius()).clip(from, to);
                if (clipped.isPresent()) {
                    distance = Math.min(distance, clipped.get().distanceTo(from));
                }
            }

            float closeness = (float) Math.clamp((REACH - distance) / (REACH - TOUCH), 0.0, 1.0);
            targets[hand] = closeness * closeness * (3.0F - 2.0F * closeness) * MAX_LOWERING;
        }
        return targets;
    }

    public static float approach(float current, float target) {
        return current + (target - current) * (target > current ? APPROACH : RETURN);
    }

}