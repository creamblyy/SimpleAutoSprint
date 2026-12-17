// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void simpleautosprint$renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.showHudIndicator || !config.isAutoSprintEnabled) {
            return;
        }
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.options.hideGui) {
            return;
        }
        Component label = Component.translatable(
            this.minecraft.player.isSprinting() ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready"
        );
        int x = 6;
        if (config.getHudPosition() == SimpleAutoSprintConfig.HudPosition.TOP_RIGHT) {
            int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
            x = Math.max(6, screenWidth - this.minecraft.font.width(label) - 6);
        }
        graphics.text(this.minecraft.font, label, x, 6, 0xFFFFFFFF, true);
    }
}
