package net.nicolas.calcium.mixin.client.particles;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Particle.class)
public abstract class ParticleCollisionMixin {

    @Unique private static final double FLOW_STRENGTH = 0.014;
    @Unique private static final double HORIZONTAL_DRAG = 0.8;
    @Unique private static final double VERTICAL_DRAG = 0.5;
    @Unique private static final double BLOCK_SINKING_DRAG = 0.2;
    @Unique private static final double ITEM_SINKING_DRAG = 0.15;

    @Shadow @Final protected ClientLevel level;
    @Shadow protected double x;
    @Shadow protected double y;
    @Shadow protected double z;
    @Shadow protected double xd;
    @Shadow protected double yd;
    @Shadow protected double zd;
    @Shadow private boolean stoppedByCollision;

    @ModifyExpressionValue(method = "move", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/Particle;stoppedByCollision:Z", opcode = 180))
    private boolean calcium$keepMovingAfterCollision(boolean stopped) {
        return false;
    }

    @Inject(method = "move", at = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/Vec3;x:D"), cancellable = true)
    private void calcium$stopOnlyWhenFullyBlocked(double xa, double ya, double za, CallbackInfo ci, @Local Vec3 movement) {
        if (this.stoppedByCollision) {
            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
        }

        if (xa == movement.x || ya == movement.y || za == movement.z) {
            this.stoppedByCollision = false;
        }

        if (this.stoppedByCollision) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void calcium$moveWithFluid(CallbackInfo ci) {
        Object particle = this;
        boolean isBlock = particle instanceof TerrainParticle;
        if (!isBlock && !(particle instanceof BreakingItemParticle)) {
            return;
        }

        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        FluidState fluid = this.level.getFluidState(pos);
        if (fluid.isEmpty() || pos.getY() + fluid.getHeight(this.level, pos) < this.y) {
            return;
        }

        this.xd *= HORIZONTAL_DRAG;
        this.yd *= VERTICAL_DRAG;
        this.zd *= HORIZONTAL_DRAG;
        if (this.yd < 0.0) {
            this.yd *= isBlock ? BLOCK_SINKING_DRAG : ITEM_SINKING_DRAG;
        }

        Vec3 flow = fluid.getFlow(this.level, pos).scale(FLOW_STRENGTH);
        this.xd += flow.x;
        this.yd += flow.y;
        this.zd += flow.z;
    }

}