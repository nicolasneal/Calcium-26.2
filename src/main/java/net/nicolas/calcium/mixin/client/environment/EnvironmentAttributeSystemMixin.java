package net.nicolas.calcium.mixin.client.environment;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.nicolas.calcium.core.client.BiomeColorScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(EnvironmentAttributeSystem.class)
public abstract class EnvironmentAttributeSystemMixin {

    @ModifyExpressionValue(method = "addBiomeLayer", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;distinct()Ljava/util/stream/Stream;"))
    private static Stream<EnvironmentAttribute<?>> calcium$addEditableAttributes(Stream<EnvironmentAttribute<?>> attributes) {
        return Stream.concat(attributes, BiomeColorScreen.ATTRIBUTES.stream()).distinct();
    }

}