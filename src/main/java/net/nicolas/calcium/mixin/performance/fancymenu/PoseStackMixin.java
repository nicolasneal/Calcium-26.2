package net.nicolas.calcium.mixin.performance.fancymenu;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = PoseStack.class, priority = 1500)
public abstract class PoseStackMixin {}