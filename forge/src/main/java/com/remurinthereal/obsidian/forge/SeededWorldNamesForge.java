package com.remurinthereal.obsidian.forge;

import net.minecraftforge.fml.common.Mod;

import com.remurinthereal.obsidian.SeededWorldNames;

@Mod(SeededWorldNames.MOD_ID)
public final class SeededWorldNamesForge {
    public SeededWorldNamesForge() {
        // Run our common setup.
        SeededWorldNames.init();
    }
}
