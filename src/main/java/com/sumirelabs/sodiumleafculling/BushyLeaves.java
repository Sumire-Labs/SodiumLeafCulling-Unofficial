package com.sumirelabs.sodiumleafculling;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.util.RandomSource;
//?} elif >=1.21.5 {
/*import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.util.RandomSource;
*///?} elif >=1.19 {
/*import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
*///?} else {
/*import java.util.Random;
import net.minecraft.client.resources.model.BakedModel;
*///?}

/**
 * Finds leaf models with quads that are not on a block face, such as bushy leaves from
 * resource packs or Better Foliage. Answers are remembered per block state together with
 * its model, so a resource pack change is noticed. Adapted from the original Sodium Leaf
 * Culling by Txni (MIT).
 */
final class BushyLeaves {
    private static final long SEED = 42L;
    private static final ConcurrentHashMap<BlockState, Entry> MODELS = new ConcurrentHashMap<>();

    private static final class Entry {
        final Object model;
        final boolean bushy;

        Entry(Object model, boolean bushy) {
            this.model = model;
            this.bushy = bushy;
        }
    }

    private BushyLeaves() { }

    static boolean isBushy(BlockState state) {
        Object model;
        try {
            model = model(state);
        } catch (RuntimeException | LinkageError e) {
            // Models are not loaded yet; nothing is being meshed either.
            return false;
        }
        if (model == null) return false;
        Entry known = MODELS.get(state);
        if (known != null && known.model == model) return known.bushy;
        boolean bushy;
        try {
            bushy = hasFreeQuads(model, state);
        } catch (RuntimeException e) {
            bushy = false;
        }
        MODELS.put(state, new Entry(model, bushy));
        return bushy;
    }

    private static Object model(BlockState state) {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return null;
        //? if >=26.1 {
        return client.getModelManager().getBlockStateModelSet().get(state);
        //?} else {
        /*return client.getBlockRenderer().getBlockModel(state);
        *///?}
    }

    /** Quads without a cull face are the ones Sodium draws regardless of neighbors. */
    private static boolean hasFreeQuads(Object model, BlockState state) {
        //? if >=26.1 {
        List<BlockStateModelPart> parts = new ArrayList<>();
        ((BlockStateModel) model).collectParts(RandomSource.create(SEED), parts);
        for (BlockStateModelPart part : parts) {
            if (!part.getQuads(null).isEmpty()) return true;
        }
        return false;
        //?} elif >=1.21.5 {
        /*List<BlockModelPart> parts = new ArrayList<>();
        ((BlockStateModel) model).collectParts(RandomSource.create(SEED), parts);
        for (BlockModelPart part : parts) {
            if (!part.getQuads(null).isEmpty()) return true;
        }
        return false;
        *///?} elif >=1.19 {
        /*return !((BakedModel) model).getQuads(state, null, RandomSource.create(SEED)).isEmpty();
        *///?} else {
        /*return !((BakedModel) model).getQuads(state, null, new Random(SEED)).isEmpty();
        *///?}
    }
}
