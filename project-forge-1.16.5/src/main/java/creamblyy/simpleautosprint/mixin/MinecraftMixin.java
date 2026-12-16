// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.forge.SimpleAutoSprintKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public ClientPlayerEntity player;

    @Inject(method = "tick", at = @At("TAIL"))
    private void simpleautosprint$onClientTick(CallbackInfo ci) {
        while (SimpleAutoSprintKeybinds.TOGGLE_KEY.consumeClick()) {
            SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
            if (config == null) {
                continue;
            }
            config.isAutoSprintEnabled = !config.isAutoSprintEnabled;
            SimpleAutoSprintConfig.save();
            if (this.player != null) {
                this.player.displayClientMessage(new TranslationTextComponent(
                    config.isAutoSprintEnabled ? "message.simpleautosprint.enabled" : "message.simpleautosprint.disabled"
                ), true);
            }
        }
    }
}
