package com.remurinthereal.obsidian.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.levelgen.WorldOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalLong;

@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {
    @Redirect(method = "openFresh", at = @At(value = "INVOKE", target = "Ljava/util/OptionalLong;empty()Ljava/util/OptionalLong;"))
    private static OptionalLong openFresh() {
        return OptionalLong.of(WorldOptions.randomSeed());
    }

    @Mixin(CreateWorldScreen.GameTab.class)
    public static class GameTabMixin {
        @Shadow @Final
        public EditBox nameEdit;

        @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/worldselection/WorldCreationUiState;addListener(Ljava/util/function/Consumer;)V"))
        private void init(CreateWorldScreen createWorldScreen, CallbackInfo ci) {
            createWorldScreen.getUiState().addListener(state -> {
                if (nameEdit.getValue().equals(state.getName())) nameEdit.setValue(state.getName());
            });
        }
    }

    @Mixin(CreateWorldScreen.WorldTab.class)
    public static class WorldTabMixin {
        @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 6))
        private static MutableComponent clinit(String string) {
            return Component.literal("0");
        }
    }
}
