package com.remurinthereal.obsidian.mixin;

import com.remurinthereal.obsidian.SeededWorldNames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Collectors;

@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {
    @Shadow
    public abstract String getSeed();

    @Shadow
    public abstract void setName(String string);

    @Shadow
    @Final
    private static Component DEFAULT_WORLD_NAME;

    @Shadow
    public abstract String getName();

    @Unique private static final int MAX_WORLD_NAME_LENGTH = 32;

    @Unique private static final ResourceLocation WORLD_NAME_FORMATS_LOCATION = SeededWorldNames.makeResourceLocation("texts/world_name_formats.txt");
    @Unique private static final ResourceLocation ADJECTIVES_LOCATION = SeededWorldNames.makeResourceLocation("texts/world_name_adjectives.txt");
    @Unique private static final ResourceLocation LOCATIONS_LOCATION =  SeededWorldNames.makeResourceLocation( "texts/world_name_locations.txt");
    @Unique private static final ResourceLocation NOUNS_LOCATION =  SeededWorldNames.makeResourceLocation( "texts/world_name_nouns.txt");

    private List<String> possibleWorldNameFormats;

    private List<String> possibleNouns;
    private List<String> possibleLocations;
    private List<String> possibleAdjectives;

    private RandomSource randomSource;
    private String lastGeneratedName = "";

    @Unique
    private String generateNameForSeed() {
        return generateNameForSeed(getSeed());
    }

    @Unique
    private String generateNameForSeed(String seed) {
        var optional = WorldOptions.parseSeed(seed);
        if (optional.isEmpty()) return generateNameForSeed(0);

        return generateNameForSeed(optional.getAsLong());
    }

    @Unique
    private String generateNameForSeed(long seed) {
        if (randomSource == null) randomSource = RandomSource.create();
        randomSource.setSeed(seed);

        if (possibleWorldNameFormats.isEmpty()) {
            return DEFAULT_WORLD_NAME.getString();
        }

        String generatedName = "";

        for(int i = 0; i < 3; i++) {
            generatedName = possibleWorldNameFormats.get(randomSource.nextInt(possibleWorldNameFormats.size()));

            while (generatedName.contains("${noun}")) {
                if (possibleNouns.isEmpty()) {
                    continue;
                }

                generatedName = generatedName.replace("${noun}", possibleNouns.get(randomSource.nextInt(possibleNouns.size())));
            }

            while (generatedName.contains("${location}")) {
                if (possibleNouns.isEmpty()) {
                    continue;
                }

                generatedName = generatedName.replace("${location}", possibleLocations.get(randomSource.nextInt(possibleLocations.size())));
            }

            while (generatedName.contains("${adjective}")) {
                if (possibleAdjectives.isEmpty()) {
                    continue;
                }

                generatedName = generatedName.replace("${adjective}", possibleAdjectives.get(randomSource.nextInt(possibleAdjectives.size())));
            }

            if (!generatedName.isEmpty() && generatedName.length() <= MAX_WORLD_NAME_LENGTH) {
                lastGeneratedName = generatedName;
                return generatedName;
            }
        }

        return DEFAULT_WORLD_NAME.getString();
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void init(Path path, WorldCreationContext worldCreationContext, Optional<ResourceKey<WorldPreset>> optional, OptionalLong optionalLong, CallbackInfo ci) {
        possibleWorldNameFormats = seeded_world_names$getStringsFromLocation(WORLD_NAME_FORMATS_LOCATION);

        possibleNouns = seeded_world_names$getStringsFromLocation(NOUNS_LOCATION);
        possibleLocations = seeded_world_names$getStringsFromLocation(LOCATIONS_LOCATION);
        possibleAdjectives = seeded_world_names$getStringsFromLocation(ADJECTIVES_LOCATION);

        setName(generateNameForSeed());
    }

    @Inject(method = "setSeed", at = @At("RETURN"))
    private void setSeed(String string, CallbackInfo ci) {
        if (shouldGenerateNextName()) {
            setName(generateNameForSeed(string));
        }
    }

    @Inject(method = "getSeed", at = @At("RETURN"), cancellable = true)
    private void getSeed(CallbackInfoReturnable<String> cir) {
        if (cir.getReturnValue().isBlank()) cir.setReturnValue("0");
    }

    private boolean shouldGenerateNextName() {
        return getName().equals(lastGeneratedName) || lastGeneratedName.isBlank() || getName().isBlank();
    }

    @Unique
    protected List<String> seeded_world_names$getStringsFromLocation(ResourceLocation resourceLocation) {
        try (BufferedReader bufferedReader = Minecraft.getInstance().getResourceManager().openAsReader(resourceLocation)) {
            return bufferedReader.lines().map(String::trim).filter((string) -> string.hashCode() != 125780783).collect(Collectors.toList());
        } catch (IOException exception) {
            return Collections.emptyList();
        }
    }
}
