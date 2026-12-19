package com.sumirelabs.sodiumleafculling;

//? if sodium_modern_config {
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// Adds the Leaf Culling page through Sodium's public config API. Sodium finds
// this class through the "sodium:config_api_user" entrypoint on Fabric and
// through the annotation on NeoForge, so no Mixin into Sodium's settings
// screen is needed. Older Sodium and Embeddium releases have no such API and
// keep using SodiumGameOptionPagesMixin.
//? if neoforge {
/*@net.caffeinemc.mods.sodium.api.config.ConfigEntryPointForge("seleafculling")
*///?}
public final class LeafCullingSodiumConfig implements ConfigEntryPoint {
    private static final StorageEventHandler STORAGE = () -> LeafCullingConfig.get().save();

    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        builder.registerOwnModOptions().setName("Leaf Culling").addPage(createPage(builder));
    }

    static OptionPageBuilder createPage(ConfigBuilder builder) {
        LeafCullingConfig config = LeafCullingConfig.get();
        Identifier distanceToggle = Identifier.fromNamespaceAndPath("sodiumleafculling", "performance.distance_leaf_culling");
        return builder.createOptionPage()
            .setName(LeafCulling.translatable("sodiumleafculling.options.page"))
            .addOptionGroup(builder.createOptionGroup()
                .addOption(builder.createEnumOption(
                        Identifier.fromNamespaceAndPath("sodiumleafculling", "performance.leaf_culling"), LeafCullingQuality.class)
                    .setStorageHandler(STORAGE)
                    .setName(LeafCulling.translatable("sodiumleafculling.options.leaf_culling.name"))
                    .setTooltip(LeafCulling.translatable("sodiumleafculling.options.leaf_culling.tooltip"))
                    .setDefaultValue(LeafCullingQuality.SOLID)
                    .setBinding(config::sodiumleafculling$setQuality, config::sodiumleafculling$getQuality)
                    .setImpact(OptionImpact.MEDIUM)
                    .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                .addOption(builder.createBooleanOption(distanceToggle)
                    .setStorageHandler(STORAGE)
                    .setName(LeafCulling.translatable("sodiumleafculling.options.distance_leaf_culling.name"))
                    .setTooltip(LeafCulling.translatable("sodiumleafculling.options.distance_leaf_culling.tooltip"))
                    .setDefaultValue(false)
                    .setBinding(config::sodiumleafculling$setDistanceCullingEnabled, config::sodiumleafculling$isDistanceCullingEnabled)
                    .setImpact(OptionImpact.MEDIUM)
                    .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                .addOption(builder.createIntegerOption(
                        Identifier.fromNamespaceAndPath("sodiumleafculling", "performance.leaf_culling_distance"))
                    .setStorageHandler(STORAGE)
                    .setName(LeafCulling.translatable("sodiumleafculling.options.leaf_culling_distance.name"))
                    .setTooltip(LeafCulling.translatable("sodiumleafculling.options.leaf_culling_distance.tooltip"))
                    .setDefaultValue(DistanceLeafCulling.DEFAULT_DISTANCE)
                    .setRange(DistanceLeafCulling.MIN_DISTANCE, DistanceLeafCulling.MAX_DISTANCE, 1)
                    .setValueFormatter(value -> Component.literal(Integer.toString(value)))
                    .setEnabledProvider(state -> state.readBooleanOption(distanceToggle), distanceToggle)
                    .setBinding(config::sodiumleafculling$setDistance, config::sodiumleafculling$getDistance)
                    .setImpact(OptionImpact.MEDIUM)
                    .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD))
                .addOption(builder.createBooleanOption(
                        Identifier.fromNamespaceAndPath("sodiumleafculling", "cull_adjacent_blocks"))
                    .setStorageHandler(STORAGE)
                    .setName(LeafCulling.translatable("sodiumleafculling.options.cull_adjacent_blocks.name"))
                    .setTooltip(LeafCulling.translatable("sodiumleafculling.options.cull_adjacent_blocks.tooltip"))
                    .setDefaultValue(false)
                    .setBinding(config::setCullAdjacentBlocks, config::cullAdjacentBlocks)
                    .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD)));
    }
}
//?}
