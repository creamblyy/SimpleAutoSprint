// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.fabric.SimpleAutoSprintKeybinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.TranslatableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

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
                this.player.displayClientMessage(new TranslatableComponent(
                    config.isAutoSprintEnabled ? "message.simpleautosprint.enabled" : "message.simpleautosprint.disabled"
                ), true);
            }
        }
    }
}
