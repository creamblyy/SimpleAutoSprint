// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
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

    @Shadow
    public abstract Font getFont();

    @Inject(method = "render", at = @At("TAIL"))
    private void simpleautosprint$renderHud(PoseStack poseStack, float partialTick, CallbackInfo ci) {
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
            ? new TranslatableComponent(sprinting ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready")
            : new TextComponent(custom);
        int padX = config.hudBackground ? 4 : 0;
        int padY = config.hudBackground ? 2 : 0;
        int boxW = this.getFont().width(label) + padX * 2;
        int boxH = 9 + padY * 2;
        int x = config.resolveHudX(this.minecraft.getWindow().getGuiScaledWidth(), boxW);
        int y = config.resolveHudY(this.minecraft.getWindow().getGuiScaledHeight(), boxH);
        if (config.hudBackground) {
            GuiComponent.fill(poseStack, x, y, x + boxW, y + boxH, 0x70000000);
        }
        this.getFont().drawShadow(poseStack, label, (float) (x + padX), (float) (y + padY + (config.hudBackground ? 1 : 0)), 0xFFFFFFFF);
    }
}
