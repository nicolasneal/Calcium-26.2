package net.nicolas.calcium.core.client.biomeblend.cache;

import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.util.Util;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Stack;
import java.util.concurrent.locks.ReentrantLock;

public final class SliceCache {
    public static final long INVALID_KEY = -1L;
    private static final int KEY_X_POS_BITS = 23;
    private static final int KEY_Z_POS_BITS = 23;
    private static final int KEY_Y_POS_BITS = 7;
    private static final int KEY_H_POS_BITS = 46;
    private static final int KEY_POS_BITS = 53;
    private static final int KEY_COLOR_TYPE_BITS = 11;
    public final ColorConfig colorConfig;
    public final CacheConfig cacheConfig;
    private final ReentrantLock lock = new ReentrantLock();
    private final Long2ObjectLinkedOpenHashMap<Slice> blockSliceHash;
    private final Long2ObjectLinkedOpenHashMap<Slice> solidSliceHash;
    private final Stack<Slice> freeBlockSlices = new Stack<>();
    private final Stack<Slice> freeSolidSlices = new Stack<>();
    private final Long2ObjectOpenHashMap<Slice> invalidationHash = new Long2ObjectOpenHashMap();
    private long genTick = 0L;

    public SliceCache(ColorConfig colorConfig, CacheConfig cacheConfig, int blockSliceCount, int solidSliceCount) {
        this.colorConfig = colorConfig;
        this.cacheConfig = cacheConfig;
        this.blockSliceHash = new Long2ObjectLinkedOpenHashMap(blockSliceCount);
        this.solidSliceHash = new Long2ObjectLinkedOpenHashMap(solidSliceCount);
        this.allocSlices(this.freeBlockSlices, blockSliceCount, false);
        this.allocSlices(this.freeSolidSlices, solidSliceCount, true);
    }

    public boolean ownsSlice(Slice slice) {
        return slice.config == this.cacheConfig;
    }

    public static long getKey(int sliceX, int sliceY, int sliceZ, int colorType) {
        long xKey = Util.lowerBits(sliceX, 23);
        long zKey = Util.lowerBits(sliceZ, 23);
        long yKey = Util.lowerBits(sliceY, 7);
        long colorTypeKey = Util.lowerBits(colorType, 11);
        long keyPos = xKey | zKey << 23 | yKey << 46;
        return keyPos | colorTypeKey << 53;
    }

    public static long getInvalidationKey(int sliceX, int sliceZ) {
        return getKey(sliceX, 0, sliceZ, 0);
    }

    public static long getInvalidationKey(long key) {
        return Util.lowerBits(key, 46);
    }

    public Slice getSlice(int sliceX, int sliceY, int sliceZ, int colorType, boolean make, boolean solid) {
        this.lock.lock();
        Slice result = this.lockedGetSlice(sliceX, sliceY, sliceZ, colorType);
        if (result == null && make) {
            long ticket = this.getGenTick();
            result = this.lockedNewSlice(sliceX, sliceY, sliceZ, colorType, solid);
            result = this.lockedPutSlice(result, ticket);
        }

        this.lock.unlock();
        return result;
    }

    public Slice newSlice(int sliceX, int sliceY, int sliceZ, int colorType, boolean solid) {
        this.lock.lock();
        Slice result = this.lockedNewSlice(sliceX, sliceY, sliceZ, colorType, solid);
        this.lock.unlock();
        return result;
    }

    public Slice putSlice(Slice slice, long ticket) {
        this.lock.lock();
        Slice result = this.lockedPutSlice(slice, ticket);
        this.lock.unlock();
        return result;
    }

    public void releaseSlice(Slice slice) {
        this.lock.lock();
        this.lockedReleaseSlice(slice);
        this.lock.unlock();
    }

    public void invalidateBlocks(int blockMinX, int blockMinZ, int blockMaxX, int blockMaxZ, boolean includePerimeter, boolean invalidateSlices) {
        int affectedBlockMinX = blockMinX;
        int affectedBlockMinZ = blockMinZ;
        int affectedBlockMaxX = blockMaxX;
        int affectedBlockMaxZ = blockMaxZ;
        if (includePerimeter) {
            affectedBlockMinX -= this.cacheConfig.perimeter;
            affectedBlockMinZ -= this.cacheConfig.perimeter;
            affectedBlockMaxX += this.cacheConfig.perimeter;
            affectedBlockMaxZ += this.cacheConfig.perimeter;
        }

        int sampleMinX = this.cacheConfig.floorBlockToSample(affectedBlockMinX);
        int sampleMinZ = this.cacheConfig.floorBlockToSample(affectedBlockMinZ);
        int sampleMaxX = this.cacheConfig.ceilBlockToSample(affectedBlockMaxX);
        int sampleMaxZ = this.cacheConfig.ceilBlockToSample(affectedBlockMaxZ);
        this.invalidateSlices(sampleMinX, sampleMinZ, sampleMaxX, sampleMaxZ, invalidateSlices);
    }

    public void invalidateChunk(int chunkX, int chunkZ, boolean includePerimeter, boolean invalidateSlices) {
        int blockMinX = Util.chunkToBlock(chunkX);
        int blockMinZ = Util.chunkToBlock(chunkZ);
        int blockMaxX = Util.chunkToBlock(chunkX + 1);
        int blockMaxZ = Util.chunkToBlock(chunkZ + 1);
        this.invalidateBlocks(blockMinX, blockMinZ, blockMaxX, blockMaxZ, includePerimeter, invalidateSlices);
    }

    public void destroy() {
        this.lock.lock();
        ObjectIterator var1 = this.blockSliceHash.values().iterator();

        while (var1.hasNext()) {
            Slice slice = (Slice)var1.next();
            slice.markAsInvalid();
            this.lockedReleaseSlice(slice);
        }

        var1 = this.solidSliceHash.values().iterator();

        while (var1.hasNext()) {
            Slice slice = (Slice)var1.next();
            slice.markAsInvalid();
            this.lockedReleaseSlice(slice);
        }

        this.lock.unlock();
    }

    public long getGenTick() {
        return this.genTick;
    }

    private void lockedInvalidateSlice(Slice slice) {
        this.lockedRemoveFromHash(slice);
        slice.markAsInvalid();
    }

    private void lockedInvalidateSlices(int sliceX, int sliceZ) {
        long invalidationKey = getInvalidationKey(sliceX, sliceZ);
        Slice first = (Slice)this.invalidationHash.get(invalidationKey);
        Slice current = first;

        while (current != null) {
            Slice next = current.next;
            this.lockedInvalidateSlice(current);
            current = next;
        }
    }

    private void lockedInvalidateSamplesInSlice(Slice slice, int minX, int minZ, int maxX, int maxZ) {
        int minY = 0;
        int maxY = this.cacheConfig.sliceSize;
        if (!slice.isSolid()) {
            for (int z = minZ; z < maxZ; z++) {
                for (int y = minY; y < maxY; y++) {
                    for (int x = minX; x < maxX; x++) {
                        slice.setColor(x, y, z, 0);
                    }
                }
            }
        } else {
            this.lockedInvalidateSlice(slice);
        }
    }

    private void lockedInvalidateSamplesInSlices(int sliceX, int sliceZ, int sampleMinX, int sampleMinZ, int sampleMaxX, int sampleMaxZ) {
        int sliceSampleMinX = this.cacheConfig.getSampleFromSlice(sliceX);
        int sliceSampleMinZ = this.cacheConfig.getSampleFromSlice(sliceZ);
        int sliceSampleMaxX = this.cacheConfig.getSampleFromSlice(sliceX + 1);
        int sliceSampleMaxZ = this.cacheConfig.getSampleFromSlice(sliceZ + 1);
        int minX = Math.max(sampleMinX, sliceSampleMinX);
        int minZ = Math.max(sampleMinZ, sliceSampleMinZ);
        int maxX = Math.min(sampleMaxX, sliceSampleMaxX);
        int maxZ = Math.min(sampleMaxZ, sliceSampleMaxZ);
        int inSliceMinX = minX - sliceSampleMinX;
        int inSliceMinZ = minZ - sliceSampleMinZ;
        int inSliceMaxX = maxX - sliceSampleMinX;
        int inSliceMaxZ = maxZ - sliceSampleMinZ;
        long invalidationKey = getInvalidationKey(sliceX, sliceZ);
        Slice first = (Slice)this.invalidationHash.get(invalidationKey);
        Slice current = first;

        while (current != null) {
            Slice next = current.next;
            this.lockedInvalidateSamplesInSlice(current, inSliceMinX, inSliceMinZ, inSliceMaxX, inSliceMaxZ);
            current = next;
        }
    }

    private void invalidateSlices(int sampleMinX, int sampleMinZ, int sampleMaxX, int sampleMaxZ, boolean invalidateSlices) {
        int sliceMinX = this.cacheConfig.floorSampleToSlice(sampleMinX);
        int sliceMinZ = this.cacheConfig.floorSampleToSlice(sampleMinZ);
        int sliceMaxX = this.cacheConfig.ceilSampleToSlice(sampleMaxX);
        int sliceMaxZ = this.cacheConfig.ceilSampleToSlice(sampleMaxZ);
        this.lock.lock();
        this.genTick++;

        for (int sliceZ = sliceMinZ; sliceZ < sliceMaxZ; sliceZ++) {
            for (int sliceX = sliceMinX; sliceX < sliceMaxX; sliceX++) {
                if (invalidateSlices) {
                    this.lockedInvalidateSlices(sliceX, sliceZ);
                } else {
                    this.lockedInvalidateSamplesInSlices(sliceX, sliceZ, sampleMinX, sampleMinZ, sampleMaxX, sampleMaxZ);
                }
            }
        }

        this.lock.unlock();
    }

    private Stack<Slice> getFreeList(boolean solid) {
        Stack<Slice> result;
        if (solid) {
            result = this.freeSolidSlices;
        } else {
            result = this.freeBlockSlices;
        }

        return result;
    }

    private Stack<Slice> getFreeList(Slice slice) {
        return this.getFreeList(slice.isSolid());
    }

    private Long2ObjectLinkedOpenHashMap<Slice> getHash(boolean solid) {
        Long2ObjectLinkedOpenHashMap<Slice> result;
        if (solid) {
            result = this.solidSliceHash;
        } else {
            result = this.blockSliceHash;
        }

        return result;
    }

    private Long2ObjectLinkedOpenHashMap<Slice> getHash(Slice slice) {
        return this.getHash(slice.isSolid());
    }

    private void allocSlices(Stack<Slice> freeList, int count, boolean solid) {
        freeList.setSize(count);

        for (int index = 0; index < count; index++) {
            Slice slice = new Slice(this.cacheConfig, this.cacheConfig.sliceSize, this.cacheConfig.sliceSize, solid);
            freeList.set(index, slice);
        }
    }

    private void lockedReleaseSlice(Slice slice) {
        int refCount = slice.release();
        if (refCount == 0) {
            this.lockedAddToFreeList(slice);
        }
    }

    private void lockedAddToFreeList(Slice slice) {
        Stack<Slice> freeList = this.getFreeList(slice);
        freeList.add(slice);
    }

    private void lockedAddToInvalidationHash(Slice slice) {
        long invalidationKey = slice.getInvalidationKey();
        Slice parent = (Slice)this.invalidationHash.get(invalidationKey);
        if (parent != null) {
            parent.linkInsert(slice);
        } else {
            this.invalidationHash.put(invalidationKey, slice);
        }
    }

    private void lockedAddToHash(Slice slice) {
        Long2ObjectLinkedOpenHashMap<Slice> hash = this.getHash(slice);
        hash.putAndMoveToFirst(slice.key, slice);
        slice.acquire();
        this.lockedAddToInvalidationHash(slice);
    }

    private void lockedRemoveFromInvalidationHash(Slice slice) {
        if (slice.prev == null) {
            this.invalidationHash.remove(slice.getInvalidationKey());
            if (slice.next != null) {
                Slice nextSlice = slice.next;
                this.invalidationHash.put(nextSlice.getInvalidationKey(), slice.next);
            }
        }

        slice.linkRemove();
    }

    private void lockedRemoveFromHash(Slice slice) {
        Long2ObjectLinkedOpenHashMap<Slice> hash = this.getHash(slice);
        hash.remove(slice.key);
        this.lockedRemoveFromInvalidationHash(slice);
        this.lockedReleaseSlice(slice);
    }

    private Slice lockedGetSlice(long key) {
        Slice result = (Slice)this.blockSliceHash.getAndMoveToFirst(key);
        if (result == null) {
            result = (Slice)this.solidSliceHash.getAndMoveToFirst(key);
        }

        if (result != null) {
            result.acquire();
        }

        return result;
    }

    private Slice lockedGetSlice(int sliceX, int sliceY, int sliceZ, int colorType) {
        long key = getKey(sliceX, sliceY, sliceZ, colorType);
        return this.lockedGetSlice(key);
    }

    private Slice lockedPutSlice(Slice slice, long ticket) {
        slice.ticket = ticket;
        Slice storedSlice = this.lockedGetSlice(slice.key);
        Slice result;
        if (storedSlice != null && storedSlice.ticket >= slice.ticket) {
            slice.markAsInvalid();
            this.lockedReleaseSlice(slice);
            result = storedSlice;
        } else {
            if (storedSlice != null) {
                this.lockedInvalidateSlice(storedSlice);
                this.lockedReleaseSlice(storedSlice);
            }

            this.lockedAddToHash(slice);
            result = slice;
        }

        return result;
    }

    private Slice lockedEvictLRUSlice(Long2ObjectLinkedOpenHashMap<Slice> hash) {
        Slice result = null;
        int hashSize = hash.size();

        for (int index = 0; index < hashSize; index++) {
            Slice slice = (Slice)hash.removeLast();
            if (slice.getReferenceCount() == 1) {
                result = slice;
                break;
            }

            hash.putAndMoveToFirst(slice.key, slice);
        }

        if (result != null) {
            result.release();
            this.lockedRemoveFromInvalidationHash(result);
        }

        return result;
    }

    private Slice lockedNewSlice(int sliceX, int sliceY, int sliceZ, int colorType, boolean solid) {
        long key = getKey(sliceX, sliceY, sliceZ, colorType);
        Stack<Slice> freeList = this.getFreeList(solid);
        Long2ObjectLinkedOpenHashMap<Slice> hash = this.getHash(solid);
        Slice result;
        if (!freeList.empty()) {
            result = freeList.pop();
        } else {
            result = this.lockedEvictLRUSlice(hash);
        }

        result.markAsInvalid();
        result.init(key);
        result.acquire();
        return result;
    }

}
