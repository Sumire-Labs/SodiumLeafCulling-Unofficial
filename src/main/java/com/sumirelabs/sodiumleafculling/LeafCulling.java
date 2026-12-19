package com.sumirelabs.sodiumleafculling;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunkSection;
//? if legacy_component {
/*import net.minecraft.network.chat.TranslatableComponent;
*///?}
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}

public final class LeafCulling {
    private static final Direction[] VALUES = Direction.values();
    public static final DistanceLeafCulling DISTANCE = new DistanceLeafCulling();
    private static final ThreadLocal<LeafOcclusionCache> WORKER = ThreadLocal.withInitial(LeafOcclusionCache::new);
    private static volatile Exclusions exclusions = new Exclusions(Collections.emptySet());

    /** Resolved exclusion decisions for one excluded_leaf_blocks set; replaced when the set changes. */
    private static final class Exclusions {
        final Set<String> ids;
        final Map<Block, Boolean> cullable = new ConcurrentHashMap<>();

        Exclusions(Set<String> ids) {
            this.ids = ids;
        }
    }

    private LeafCulling() { }

    /** Start of a terrain mesh build on this worker thread. */
    public static void beginBuild(int sectionX, int sectionY, int sectionZ) {
        LeafOcclusionCache worker = WORKER.get();
        worker.begin();
        worker.distance = DISTANCE.beginBuild(sectionX, sectionY, sectionZ);
    }

    /** End of a terrain mesh build on this worker thread. */
    public static void endBuild(boolean success) {
        WORKER.get().end();
        DISTANCE.endBuild(success);
    }

    /** Occlusion memoization only, without a distance build (used by the integration smoke test). */
    public static void beginOcclusionBuild() {
        WORKER.get().begin();
    }

    public static void endOcclusionBuild() {
        WORKER.get().end();
    }

    public static Component translatable(String key) {
        //? if legacy_component {
        /*return new TranslatableComponent(key);
        *///?} else {
        return Component.translatable(key);
        //?}
    }

    public static LeafCullingQuality getQuality() {
        return settings().sodiumleafculling$getQuality();
    }

    public static LeafCullingConfig settings() {
        return LeafCullingConfig.get();
    }

    /**
     * A leaf block: Minecraft's leaf class, or any block in the leaves tag, so modded
     * leaves that do not extend {@link LeavesBlock} are culled too.
     */
    public static boolean isLeaves(BlockState state) {
        return state.getBlock() instanceof LeavesBlock || state.is(BlockTags.LEAVES);
    }

    /** Opted-out models must neither be changed nor serve as opaque leaf occluders. */
    public static boolean isCullableLeaf(BlockState state) {
        Block block = state.getBlock();
        if (!isLeaves(state)) return false;
        Set<String> ids = settings().getExcludedLeafBlocks();
        if (ids.isEmpty()) return true;
        // Resolving a block's ID builds a string; do it once per block for each exclusion set.
        Exclusions current = exclusions;
        if (current.ids != ids) exclusions = current = new Exclusions(ids);
        Boolean cullable = current.cullable.get(block);
        if (cullable == null) {
            Object id = /*? if >=1.19.3 {*/BuiltInRegistries/*?} else {*//*Registry*//*?}*/.BLOCK.getKey(block);
            cullable = id == null || !ids.contains(id.toString());
            current.cullable.put(block, cullable);
        }
        return cullable;
    }

    public static boolean shouldCullAdjacentBlockFace(BlockGetter view, BlockPos pos, BlockState state,
                                                       int leafX, int leafY, int leafZ) {
        // This optional optimization only uses work the leaf renderer already did.
        // A missing entry leaves the original face intact, rather than scanning again.
        if (!sectionInterior(leafX) || !sectionInterior(leafY) || !sectionInterior(leafZ)) return false;
        LeafOcclusionCache worker = WORKER.get();
        if (!worker.knownSolidLeaf(view, leafX, leafY, leafZ) ||
                !state.isSolidRender(/*? if <1.21.2 {*//*view, pos*//*?}*/)) return false;
        // An enclosed bushy leaf keeps its transparency, so the face behind it stays visible.
        return !isBushy(worker, view.getBlockState(worker.neighbor.set(leafX, leafY, leafZ)));
    }

    /**
     * Whether a leaf's model has quads that are not on a block face, such as bushy leaves
     * from resource packs or Better Foliage. Such a leaf is never drawn solid, because its
     * overhanging quads would turn opaque. Repeated questions in one build reuse the answer.
     */
    static boolean isBushy(LeafOcclusionCache worker, BlockState state) {
        if (worker.active && worker.bushyState == state) return worker.bushy;
        boolean bushy = BushyLeaves.isBushy(state);
        if (worker.active) {
            worker.bushyState = state;
            worker.bushy = bushy;
        }
        return bushy;
    }

    static boolean sectionInterior(int coordinate) {
        int local = coordinate & 15;
        return local != 0 && local != 15;
    }

    public static boolean canCullAdjacentBlocks() {
        LeafCullingConfig config = settings();
        return config.cullAdjacentBlocks() && config.sodiumleafculling$getQuality() == LeafCullingQuality.SOLID;
    }

    public static boolean isDistant(BlockPos pos) {
        DistanceLeafCulling.Build build = WORKER.get().distance;
        return build != null && build.isDistant(pos.getX(), pos.getY(), pos.getZ());
    }

    /**
     * Whether a cullable leaf's face toward {@code facing} is hidden. The caller must have
     * checked {@link #isCullableLeaf} for the leaf itself. {@code otherPos} and
     * {@code otherState} describe the neighbor; pass null to look them up only if needed.
     */
    public static boolean shouldHideLeafFace(BlockGetter view, BlockPos pos, Direction facing,
                                             BlockPos otherPos, BlockState otherState) {
        LeafOcclusionCache worker = WORKER.get();
        DistanceLeafCulling.Build build = worker.distance;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (build != null && build.isDistant(x, y, z)) {
            if (otherPos == null) otherPos = worker.neighbor.set(pos).move(facing);
            if (otherState == null) otherState = view.getBlockState(otherPos);
            if (!isCullableLeaf(otherState)) return false;
            // A neighbor made opaque by the ordinary mode is safe regardless of its distance mesh.
            LeafCullingQuality quality = getQuality();
            boolean opaque = build.canCullAdjacentToDistant(x, y, z, otherPos.getX(), otherPos.getY(), otherPos.getZ()) ||
                    quality.isSolid() && surrounded(worker, view, otherPos, quality);
            return opaque && !isBushy(worker, otherState);
        }
        LeafCullingQuality quality = getQuality();
        if (quality == LeafCullingQuality.HOLLOW) return shouldCullSide(view, pos, facing, 2);
        if (!quality.isSolid()) return false;
        if (otherPos == null) otherPos = worker.neighbor.set(pos).move(facing);
        if (otherState == null) otherState = view.getBlockState(otherPos);
        // A bushy neighbor stays see-through, so the face behind it must remain.
        return isCullableLeaf(otherState) && surrounded(worker, view, otherPos, quality) &&
                !isBushy(worker, otherState);
    }

    /** Whether a block is meshed in the solid layer. Repeated questions about one block reuse the answer. */
    public static boolean shouldRenderSolid(BlockGetter view, BlockPos pos, BlockState state) {
        if (state == null || !isLeaves(state)) return false;
        LeafOcclusionCache worker = WORKER.get();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        int known = worker.memoSolid(state, x, y, z);
        if (known >= 0) return known == 1;
        boolean solid = false;
        if (isCullableLeaf(state)) {
            DistanceLeafCulling.Build build = worker.distance;
            if (build != null && build.isDistant(x, y, z)) {
                solid = true;
            } else {
                LeafCullingQuality quality = getQuality();
                solid = quality.isSolid() && surrounded(worker, view, pos, quality);
            }
            solid = solid && !isBushy(worker, state);
        }
        worker.rememberSolid(state, x, y, z, solid);
        return solid;
    }

    public static boolean isSectionEmpty(int sectionX, int sectionY, int sectionZ) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null || !world.hasChunk(sectionX, sectionZ)) return true;
        LevelChunkSection[] sections = world.getChunk(sectionX, sectionZ).getSections();
        int index = /*? if >=1.17 {*/world.getSectionIndexFromSectionY(sectionY)/*?} else {*//*sectionY*//*?}*/;
        if (index < 0 || index >= sections.length) return true;
        LevelChunkSection section = sections[index];
        return section == null || section./*? if >=1.18 {*/hasOnlyAir()/*?} else {*//*isEmpty()*//*?}*/;
    }

    /** Distance-mode face decision for callers outside the mesher's combined path. */
    public static boolean shouldCullDistantSide(BlockGetter view, BlockPos pos, BlockPos otherPos, BlockState otherState) {
        if (!isCullableLeaf(otherState)) return false;
        // A neighbor made opaque by the ordinary mode is safe regardless of its distance mesh.
        LeafCullingQuality quality = getQuality();
        boolean opaque = DISTANCE.canCullAdjacent(pos.getX(), pos.getY(), pos.getZ(), otherPos.getX(), otherPos.getY(), otherPos.getZ()) ||
                quality.isSolid() && surroundedByLeaves(view, otherPos, quality);
        return opaque && !isBushy(WORKER.get(), otherState);
    }

    public static boolean isFacingAir(BlockGetter view, BlockPos pos, Direction facing) {
        return view.getBlockState(pos.relative(facing)).getBlock() instanceof AirBlock;
    }

    /** The caller must have verified that pos contains a leaf block in this view. */
    public static boolean surroundedByLeaves(BlockGetter view, BlockPos pos, LeafCullingQuality quality) {
        return surrounded(WORKER.get(), view, pos, quality);
    }

    private static boolean surrounded(LeafOcclusionCache worker, BlockGetter view, BlockPos pos, LeafCullingQuality quality) {
        boolean isAggressiveMode = quality == LeafCullingQuality.SOLID_AGGRESSIVE;
        return worker.active ? worker.surrounded(view, pos, isAggressiveMode) :
                checkSurrounded(view, pos, isAggressiveMode, pos.mutable());
    }

    static boolean checkSurrounded(BlockGetter view, BlockPos pos, boolean isAggressiveMode,
                                   BlockPos.MutableBlockPos dirPos) {
        for (Direction dir : VALUES) {
            if (isAggressiveMode && (dir == Direction.DOWN || dir == Direction.UP))
                continue;

            dirPos.set(pos).move(dir);
            BlockState blockstate = view.getBlockState(dirPos);
            if (isLeaves(blockstate)) {
                if (!isCullableLeaf(blockstate)) return false;
                continue;
            }

            if (blockstate.isSolidRender(/*? if <1.21.2 {*//*view, dirPos*//*?}*/))
                continue;

            return false;
        }

        return true;
    }

    public static boolean shouldCullSide(BlockGetter view, BlockPos pos, Direction facing, int depth) {
        if (depth <= 0)
            return !isFacingAir(view, pos, facing);

        BlockPos.MutableBlockPos checkPos = pos.mutable();
        for (int i = 1; i <= depth; i++) {
            checkPos.move(facing);
            BlockState state = view.getBlockState(checkPos);
            if (state == null || !isCullableLeaf(state))
                return false;
        }

        return true;
    }
}
