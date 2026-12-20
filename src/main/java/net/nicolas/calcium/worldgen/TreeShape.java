package net.nicolas.calcium.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import org.jspecify.annotations.Nullable;

public record TreeShape(float crownShift, int radiusDelta, float density, float taper, @Nullable Direction heavySide, @Nullable Direction lean, float leanAt, @Nullable Direction secondTop) {

    public static final TreeShape NEUTRAL = new TreeShape(0.0F, 0, 1.0F, 1.0F, null, null, 1.0F, null);
    private static final ThreadLocal<TreeShape> CURRENT = ThreadLocal.withInitial(() -> NEUTRAL);

    public static TreeShape roll(RandomSource random) {
        int delta = random.nextInt(4) == 0 ? -1 : (random.nextInt(3) == 0 ? 1 : 0);
        Direction heavySide = random.nextInt(3) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        Direction lean = random.nextInt(5) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        Direction secondTop = random.nextInt(12) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        TreeShape shape = new TreeShape((random.nextFloat() - 0.5F) * 0.3F, delta, 0.7F + random.nextFloat() * 0.6F, 0.75F + random.nextFloat() * 0.5F, heavySide, lean, 0.55F + random.nextFloat() * 0.2F, secondTop);
        CURRENT.set(shape);
        return shape;
    }

    public static TreeShape current() {
        return CURRENT.get();
    }

    public int radius(int base, int min, int max) {
        return Math.clamp(base + this.radiusDelta, min, max);
    }

    public float curve(float progress) {
        return (float) Math.pow(Math.clamp(progress, 0.0F, 1.0F), this.taper);
    }

    public int sideLength(Direction direction, int length, int min, int max) {
        if (this.heavySide == null) {
            return length;
        } else if (direction == this.heavySide) {
            return Math.min(max, length + 1);
        } else {
            return direction == this.heavySide.getOpposite() ? Math.max(min, length - 1) : length;
        }
    }

}