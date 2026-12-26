package net.nicolas.calcium.core.client.biomeblend.compat;

import net.minecraft.world.level.ColorResolver;
import net.nicolas.calcium.core.client.biomeblend.ColorType;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class CustomColorResolver {

    private static final ConcurrentHashMap<ColorResolver, Integer> COLOR_TYPES = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_COLOR_TYPE = new AtomicInteger(ColorType.FOLIAGE + 1);

    private CustomColorResolver() {}

    public static int getColorType(ColorResolver resolver) {
        return COLOR_TYPES.computeIfAbsent(resolver, key -> NEXT_COLOR_TYPE.getAndIncrement());
    }

}