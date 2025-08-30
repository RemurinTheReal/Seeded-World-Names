package com.remurinthereal.obsidian.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow @Nullable private IntegratedServer singleplayerServer;

    @Redirect(method = "createTitle", at = @At(value = "INVOKE", target = "Ljava/lang/StringBuilder;append(Ljava/lang/String;)Ljava/lang/StringBuilder;", ordinal = 4))
    private StringBuilder createTitle(StringBuilder instance, String str) {
        assert singleplayerServer != null;
        return instance.append(str).append(" - ").append(singleplayerServer.getWorldData().getLevelName());
    }
}
