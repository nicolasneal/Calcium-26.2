package net.nicolas.calcium.core.util;

public interface SmoothSampler<T> {

    T calcium$sample(long ticks, float partialTick);

}
