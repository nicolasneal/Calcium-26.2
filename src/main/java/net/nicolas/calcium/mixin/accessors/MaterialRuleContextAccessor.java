package net.nicolas.calcium.mixin.accessors;

import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MaterialRuleContext.class)
public interface MaterialRuleContextAccessor {

    @Accessor("minSurfaceLevel")
    void calcium$setMinSurfaceLevel(int minSurfaceLevel);

}