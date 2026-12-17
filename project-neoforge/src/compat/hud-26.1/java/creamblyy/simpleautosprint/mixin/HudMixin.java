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
        boolean sprinting = this.minecraft.player.isSprinting();
        if (config.hudOnlyWhenSprinting && !sprinting) {
            return;
        }
        String custom = config.getHudCustomText();
        Component label = custom.isEmpty()
            ? Component.translatable(sprinting ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready")
            : Component.literal(custom);
        int padX = config.hudBackground ? 4 : 0;
        int padY = config.hudBackground ? 2 : 0;
        int boxW = this.minecraft.font.width(label) + padX * 2;
        int boxH = 9 + padY * 2;
        int x = config.resolveHudX(this.minecraft.getWindow().getGuiScaledWidth(), boxW);
        int y = config.resolveHudY(this.minecraft.getWindow().getGuiScaledHeight(), boxH);
        if (config.hudBackground) {
            graphics.fill(x, y, x + boxW, y + boxH, 0x70000000);
        }
        graphics.text(this.minecraft.font, label, x + padX, y + padY + (config.hudBackground ? 1 : 0), 0xFFFFFFFF, true);
    }
}
