package com.sumirelabs.sodiumleafculling.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import com.sumirelabs.sodiumleafculling.LeafCulling;
import com.sumirelabs.sodiumleafculling.LeafCullingQuality;

//? if sodium_modern_renderer {
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
//?} elif sodium_caffeine {
/*import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache;
*///?} elif embeddium_modern {
/*import org.embeddedt.embeddium.impl.render.chunk.compile.pipeline.BlockOcclusionCache;
*///?} elif fabric_legacy_renderer {
/*import me.jellysquid.mods.sodium.client.render.occlusion.BlockOcclusionCache;
*///?} else {
/*import me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache;
*///?}

//? if >=26.1 {
import net.minecraft.client.renderer.block.BlockAndTintGetter;
//?} elif sodium_modern_renderer {
/*import net.minecraft.world.level.BlockAndTintGetter;
*///?}

//? if sodium_modern_renderer {
@Mixin(value = AbstractBlockRenderContext.class, remap = false, priority = 100)
public class BlockOcclusionCacheMixin {

    @Shadow protected BlockState state;
    @Shadow protected BlockPos pos;
    @Shadow protected BlockAndTintGetter level;

    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private void inject$shouldDrawSide(Direction facing, CallbackInfoReturnable<Boolean> cir) {
        if (state == null) return;
        if (!(state.getBlock() instanceof LeavesBlock)) {
            if (LeafCulling.canCullAdjacentBlocks() && LeafCulling.shouldCullAdjacentBlockFace(level, pos, state,
                    pos.getX() + facing.getStepX(), pos.getY() + facing.getStepY(), pos.getZ() + facing.getStepZ())) {
                cir.setReturnValue(false);
            }
            return;
        }
        // The neighbor is looked up only by the modes that need it.
        if (LeafCulling.isCullableLeaf(state) && LeafCulling.shouldHideLeafFace(level, pos, facing, null, null)) {
            cir.setReturnValue(false);
        }
    }
}
//?} else {
/*@Mixin(value = BlockOcclusionCache.class, priority = 100)
public class BlockOcclusionCacheMixin {

    @Inject(method = "shouldDrawSide", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;skipRendering(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"), locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
    private void inject$shouldDrawSide(BlockState selfState, BlockGetter view, BlockPos selfPos, Direction facing, CallbackInfoReturnable<Boolean> cir, BlockPos.MutableBlockPos otherPos, BlockState otherState) {
         if (!(selfState.getBlock() instanceof LeavesBlock)) {
             if (LeafCulling.isCullableLeaf(otherState) && LeafCulling.canCullAdjacentBlocks() &&
                     LeafCulling.shouldCullAdjacentBlockFace(view, selfPos, selfState,
                             otherPos.getX(), otherPos.getY(), otherPos.getZ())) {
                 cir.setReturnValue(false);
             }
             return;
         }
         if (LeafCulling.isCullableLeaf(selfState) &&
                 LeafCulling.shouldHideLeafFace(view, selfPos, facing, otherPos, otherState)) {
             cir.setReturnValue(false);
         }
    }
}
*///?}
