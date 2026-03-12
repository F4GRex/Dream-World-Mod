package com.jenrex.dreamworld.dimension;

import com.jenrex.dreamworld.DreamWorldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class ModDimensions {

    // This is the key that identifies our Dream World dimension
    public static final ResourceKey<Level> DREAM_WORLD_KEY = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(DreamWorldMod.MOD_ID, "dream_world")
    );

    public static void register() {
        DreamWorldMod.LOGGER.info("Dream World dimension registered!");
    }
}