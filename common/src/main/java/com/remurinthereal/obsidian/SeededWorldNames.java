package com.remurinthereal.obsidian;

import net.minecraft.resources.ResourceLocation;

public final class SeededWorldNames {
    public static final String MOD_ID = "seeded_world_names";

    public static void init() {

    }

    public static ResourceLocation makeResourceLocation(String path) {
        return ResourceLocation.tryBuild(MOD_ID, path);
    }
}
