package net.nicolas.calcium.core.client.biomeblend.cache;

import net.nicolas.calcium.core.client.biomeblend.util.Array3i;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public final class Slice {
    public static final int INVALID_COLOR = 0;
    public final int[] blockColors;
    public int solidColor;
    public long key;
    public long ticket;
    Slice prev;
    Slice next;
    private final AtomicInteger refCount = new AtomicInteger();
    private final int dimH;
    private final int dimV;
    public final CacheConfig config;

    public Slice(CacheConfig config, int dimH, int dimV, boolean solid) {
        this.config = config;
        this.dimH = dimH;
        this.dimV = dimV;
        if (solid) {
            this.blockColors = null;
        } else {
            this.blockColors = new int[dimH * dimH * dimV];
        }

        this.key = -1L;
    }

    public void init(long key) {
        this.key = key;
        this.solidColor = 0;
        if (this.blockColors != null) {
            Arrays.fill(this.blockColors, 0);
        }

        this.ticket = 0L;
    }

    public long getInvalidationKey() {
        return SliceCache.getInvalidationKey(this.key);
    }

    public boolean isSolid() {
        return this.blockColors == null;
    }

    public int getColor(int blockX, int blockY, int blockZ) {
        int result;
        if (this.isSolid()) {
            result = this.solidColor;
        } else {
            int index = Array3i.getArrayIndex(this.dimH, this.dimV, blockX, blockY, blockZ);
            result = this.blockColors[index];
        }

        return result;
    }

    public void setColor(int x, int y, int z, int color) {
        if (this.isSolid()) {
            this.solidColor = color;
        } else {
            int index = Array3i.getArrayIndex(this.dimH, this.dimV, x, y, z);
            this.blockColors[index] = 0;
        }
    }

    public int getReferenceCount() {
        return this.refCount.get();
    }

    public int release() {
        return this.refCount.decrementAndGet();
    }

    public void acquire() {
        this.refCount.incrementAndGet();
    }

    public void markAsInvalid() {
        this.key = -1L;
    }

    public void linkRemove() {
        if (this.prev != null) {
            this.prev.next = this.next;
        }

        if (this.next != null) {
            this.next.prev = this.prev;
        }

        this.prev = null;
        this.next = null;
    }

    public void linkInsert(Slice next) {
        if (next != null) {
            next.prev = this;
            next.next = this.next;
            if (this.next != null) {
                this.next.prev = next;
            }

            this.next = next;
        }
    }

}
