// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ui;

import com.mojang.blaze3d.vertex.PoseStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class SimpleAutoSprintScreen extends Screen {
    private final Screen parent;

    boolean enabled;
    boolean keepAfterAttack;
    boolean keepOnLadders;
    boolean keepInWater;
    boolean keepOnCollision;
    boolean sprintWhileFlying;
    boolean showHud;
    SimpleAutoSprintConfig.HudPosition hudPosition;
    float hudX;
    float hudY;
    boolean hudOnlyWhenSprinting;
    boolean hudBackground;
    String hudCustomText;

    public SimpleAutoSprintScreen(Screen parent) {
        super(Component.translatable("text.autoconfig.simpleautosprint.title"));
        this.parent = parent;
        this.loadFrom(SimpleAutoSprintConfig.getInstance());
    }

    private void loadFrom(SimpleAutoSprintConfig cfg) {
        this.enabled = cfg.isAutoSprintEnabled;
        this.keepAfterAttack = cfg.keepSprintAfterAttack;
        this.keepOnLadders = cfg.keepSprintOnLadders;
        this.keepInWater = cfg.keepSprintInWater;
        this.keepOnCollision = cfg.keepSprintOnCollision;
        this.sprintWhileFlying = cfg.sprintWhileFlying;
        this.showHud = cfg.showHudIndicator;
        this.hudPosition = cfg.getHudPosition();
        this.hudX = cfg.hudX;
        this.hudY = cfg.hudY;
        this.hudOnlyWhenSprinting = cfg.hudOnlyWhenSprinting;
        this.hudBackground = cfg.hudBackground;
        this.hudCustomText = cfg.getHudCustomText();
    }

    @Override
    protected void init() {
        int rowW = 240;
        int x = (this.width - rowW) / 2;
        int y = Math.max(30, (this.height - 190) / 2);
        int gap = 23;

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.isAutoSprintEnabled", this.enabled), b -> {
            this.enabled = !this.enabled;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.isAutoSprintEnabled", this.enabled));
        }).bounds(x, y, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.keepSprintAfterAttack", this.keepAfterAttack), b -> {
            this.keepAfterAttack = !this.keepAfterAttack;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.keepSprintAfterAttack", this.keepAfterAttack));
        }).bounds(x, y + gap, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.keepSprintOnLadders", this.keepOnLadders), b -> {
            this.keepOnLadders = !this.keepOnLadders;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.keepSprintOnLadders", this.keepOnLadders));
        }).bounds(x, y + gap * 2, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.keepSprintInWater", this.keepInWater), b -> {
            this.keepInWater = !this.keepInWater;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.keepSprintInWater", this.keepInWater));
        }).bounds(x, y + gap * 3, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.keepSprintOnCollision", this.keepOnCollision), b -> {
            this.keepOnCollision = !this.keepOnCollision;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.keepSprintOnCollision", this.keepOnCollision));
        }).bounds(x, y + gap * 4, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.sprintWhileFlying", this.sprintWhileFlying), b -> {
            this.sprintWhileFlying = !this.sprintWhileFlying;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.sprintWhileFlying", this.sprintWhileFlying));
        }).bounds(x, y + gap * 5, rowW, 20).build());

        this.addRenderableWidget(Button.builder(toggle("text.autoconfig.simpleautosprint.option.showHudIndicator", this.showHud), b -> {
            this.showHud = !this.showHud;
            b.setMessage(toggle("text.autoconfig.simpleautosprint.option.showHudIndicator", this.showHud));
        }).bounds(x, y + gap * 6, 146, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("ui.simpleautosprint.edit_hud"), b -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new HudEditorScreen(this));
            }
        }).bounds(x + 152, y + gap * 6, 88, 20).build());

        int bottomY = y + gap * 7 + 5;
        this.addRenderableWidget(Button.builder(Component.translatable("ui.simpleautosprint.reset"), b -> {
            this.loadFrom(new SimpleAutoSprintConfig());
            this.rebuildWidgets();
        }).bounds(x, bottomY, 74, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            SimpleAutoSprintConfig cfg = SimpleAutoSprintConfig.getInstance();
            cfg.isAutoSprintEnabled = this.enabled;
            cfg.keepSprintAfterAttack = this.keepAfterAttack;
            cfg.keepSprintOnLadders = this.keepOnLadders;
            cfg.keepSprintInWater = this.keepInWater;
            cfg.keepSprintOnCollision = this.keepOnCollision;
            cfg.sprintWhileFlying = this.sprintWhileFlying;
            cfg.showHudIndicator = this.showHud;
            cfg.hudPosition = this.hudPosition;
            cfg.hudX = this.hudX;
            cfg.hudY = this.hudY;
            cfg.hudOnlyWhenSprinting = this.hudOnlyWhenSprinting;
            cfg.hudBackground = this.hudBackground;
            cfg.hudCustomText = this.hudCustomText;
            SimpleAutoSprintConfig.save();
            this.onClose();
        }).bounds(x + 80, bottomY, 80, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose())
            .bounds(x + 166, bottomY, 74, 20).build());
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        int titleY = Math.max(10, (this.height - 190) / 2 - 18);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, titleY, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    static Component toggle(String key, boolean val) {
        return Component.translatable(key).append(": ").append(
            Component.translatable(val ? "ui.simpleautosprint.on" : "ui.simpleautosprint.off")
        );
    }
}
