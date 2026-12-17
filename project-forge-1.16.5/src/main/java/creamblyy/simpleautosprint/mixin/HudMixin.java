// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.IngameGui;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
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
        boolean sprinting = this.minecraft.player.isSprinting();
        if (config.hudOnlyWhenSprinting && !sprinting) {
            return;
        }
        String custom = config.getHudCustomText();
        ITextComponent label = custom.isEmpty()
            ? new TranslationTextComponent(sprinting ? "hud.simpleautosprint.sprinting" : "hud.simpleautosprint.ready")
            : new StringTextComponent(custom);
        int padX = config.hudBackground ? 4 : 0;
        int padY = config.hudBackground ? 2 : 0;
        int boxW = this.getFont().width(label) + padX * 2;
        int boxH = 9 + padY * 2;
        int x = config.resolveHudX(this.minecraft.getWindow().getGuiScaledWidth(), boxW);
        int y = config.resolveHudY(this.minecraft.getWindow().getGuiScaledHeight(), boxH);
        if (config.hudBackground) {
            AbstractGui.fill(matrixStack, x, y, x + boxW, y + boxH, 0x70000000);
        }
        this.getFont().drawShadow(matrixStack, label, (float) (x + padX), (float) (y + padY + (config.hudBackground ? 1 : 0)), 0xFFFFFFFF);
    }
}
