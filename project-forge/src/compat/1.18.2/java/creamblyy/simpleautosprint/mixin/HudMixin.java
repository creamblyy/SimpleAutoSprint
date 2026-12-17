// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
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
        TranslatableComponent label = new TranslatableComponent(
            this.minecraft.player.isSprinting() ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready"
        );
        int x = 6;
        if (config.getHudPosition() == SimpleAutoSprintConfig.HudPosition.TOP_RIGHT) {
            int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
            x = Math.max(6, screenWidth - this.getFont().width(label) - 6);
        }
        this.getFont().drawShadow(poseStack, label, (float) x, 6.0F, 0xFFFFFFFF);
    }
}
