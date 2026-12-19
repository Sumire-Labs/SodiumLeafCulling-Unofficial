package com.sumirelabs.sodiumleafculling;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Per-worker state for one terrain mesh build: memoized Solid decisions, the
 * distance build, and the last block's render-layer decision. Kept in a single
 * thread-local so each face or quad decision needs only one lookup.
 */
final class LeafOcclusionCache {
    private final byte[] results = new byte[16 * 16 * 16];
    final BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();
    /** Neighbor position for callers that do not supply one; never shared with scratch. */
    final BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
    private BlockGetter view;
    private int sectionX, sectionY, sectionZ;
    boolean active;
    /** The distance decisions of the current build, or null when distance culling is off. */
    DistanceLeafCulling.Build distance;

    // Render-layer memo: some renderers ask once per quad, but the answer only depends on the block.
    private boolean memoValid;
    private BlockState memoState;
    private int memoX, memoY, memoZ;
    private boolean memoSolid;

    // Bushy-model memo: neighboring leaves are usually the same block state.
    BlockState bushyState;
    boolean bushy;

    void begin() {
        view = null;
        active = true;
        memoValid = false;
        memoState = null;
        bushyState = null;
    }

    void end() {
        view = null;
        active = false;
        distance = null;
        memoValid = false;
        memoState = null;
        bushyState = null;
    }

    /** Returns 1 or 0 for a remembered decision about this block in this build, or -1. */
    int memoSolid(BlockState state, int x, int y, int z) {
        if (memoValid && memoState == state && memoX == x && memoY == y && memoZ == z) return memoSolid ? 1 : 0;
        return -1;
    }

    void rememberSolid(BlockState state, int x, int y, int z, boolean solid) {
        if (!active) return;
        memoValid = true;
        memoState = state;
        memoX = x;
        memoY = y;
        memoZ = z;
        memoSolid = solid;
    }

    boolean knownSolidLeaf(BlockGetter source, int x, int y, int z) {
        if (view != source || sectionX != (x >> 4) || sectionY != (y >> 4) || sectionZ != (z >> 4)) return false;
        return (results[index(x, y, z)] & 2) != 0;
    }

    private static int index(int x, int y, int z) {
        return (y & 15) << 8 | (z & 15) << 4 | (x & 15);
    }

    boolean surrounded(BlockGetter source, BlockPos pos, boolean aggressive) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (view == null) {
            // The first face lookup can point across a section boundary.
            // An interior leaf queried by the mesher is in its own section.
            if (!LeafCulling.sectionInterior(x) || !LeafCulling.sectionInterior(y) || !LeafCulling.sectionInterior(z)) {
                return LeafCulling.checkSurrounded(source, pos, aggressive, scratch);
            }
            Arrays.fill(results, (byte) 0);
            view = source;
            sectionX = x >> 4;
            sectionY = y >> 4;
            sectionZ = z >> 4;
        }
        // Neighbors just outside this section still need their normal checks.
        // Never reuse an entry for another view or for aliased coordinates.
        if (view != source || sectionX != (x >> 4) || sectionY != (y >> 4) || sectionZ != (z >> 4)) {
            return LeafCulling.checkSurrounded(source, pos, aggressive, scratch);
        }
        int index = index(x, y, z);
        int known = aggressive ? 4 : 1;
        int enclosed = known << 1;
        int entry = results[index];
        if ((entry & known) != 0) return (entry & enclosed) != 0;
        boolean result = LeafCulling.checkSurrounded(source, pos, aggressive, scratch);
        results[index] = (byte) (entry | known | (result ? enclosed : 0));
        return result;
    }
}
