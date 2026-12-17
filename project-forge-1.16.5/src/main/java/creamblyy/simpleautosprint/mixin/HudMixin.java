// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.IngameGui;
import net.minecraft.util.text.TranslationTextComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IngameGui.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    public abstract FontRenderer getFont();

    @Inject(method = "render", at = @At("TAIL"))
    private void simpleautosprint$renderHud(MatrixStack matrixStack, float partialTick, CallbackInfo ci) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.showHudIndicator || !config.isAutoSprintEnabled) {
            return;
        }
        if (this.minecraft == null || this.minecraft.player == null || this.minecraft.options.hideGui) {
            return;
        }
        TranslationTextComponent label = new TranslationTextComponent(
            this.minecraft.player.isSprinting() ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready"
        );
        int x = 6;
        if (config.getHudPosition() == SimpleAutoSprintConfig.HudPosition.TOP_RIGHT) {
            int screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
            x = Math.max(6, screenWidth - this.getFont().width(label) - 6);
        }
        this.getFont().drawShadow(matrixStack, label, (float) x, 6.0F, 0xFFFFFFFF);
    }
}
