// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ui;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final SimpleAutoSprintScreen parent;
    private final SimpleAutoSprintConfig draft;

    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    private EditBox textBox;

    public HudEditorScreen(SimpleAutoSprintScreen parent) {
        super(Component.translatable("ui.simpleautosprint.hud_editor_title"));
        this.parent = parent;
        this.draft = new SimpleAutoSprintConfig();
        this.draft.hudPosition = parent.hudPosition;
        this.draft.hudX = parent.hudX;
        this.draft.hudY = parent.hudY;
        this.draft.hudOnlyWhenSprinting = parent.hudOnlyWhenSprinting;
        this.draft.hudBackground = parent.hudBackground;
        this.draft.hudCustomText = parent.hudCustomText;
    }

    @Override
    protected void init() {
        int panelW = 240;
        int x = (this.width - panelW) / 2;
        int y = Math.max(80, this.height - 84);

        this.textBox = new EditBox(this.font, x, y, panelW, 20, Component.translatable("ui.simpleautosprint.hud_text"));
        this.textBox.setMaxLength(32);
        this.textBox.setValue(this.draft.getHudCustomText());
        this.textBox.setHint(Component.translatable("ui.simpleautosprint.hud_text_hint"));
        this.textBox.setResponder(s -> this.draft.hudCustomText = s);
        this.addRenderableWidget(this.textBox);

        this.addRenderableWidget(Button.builder(
            SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_only_sprinting", this.draft.hudOnlyWhenSprinting),
            b -> {
                this.draft.hudOnlyWhenSprinting = !this.draft.hudOnlyWhenSprinting;
                b.setMessage(SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_only_sprinting", this.draft.hudOnlyWhenSprinting));
            }
        ).bounds(x, y + 25, 138, 20).build());

        this.addRenderableWidget(Button.builder(
            SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_background", this.draft.hudBackground),
            b -> {
                this.draft.hudBackground = !this.draft.hudBackground;
                b.setMessage(SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_background", this.draft.hudBackground));
            }
        ).bounds(x + 144, y + 25, 96, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("ui.simpleautosprint.reset_pos"), b -> {
            this.draft.resetHudPosition();
        }).bounds(x, y + 50, 117, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            this.parent.showHud = true;
            this.parent.hudPosition = this.draft.hudPosition;
            this.parent.hudX = this.draft.hudX;
            this.parent.hudY = this.draft.hudY;
            this.parent.hudOnlyWhenSprinting = this.draft.hudOnlyWhenSprinting;
            this.parent.hudBackground = this.draft.hudBackground;
            this.parent.hudCustomText = this.draft.getHudCustomText();
            SimpleAutoSprintConfig cfg = SimpleAutoSprintConfig.getInstance();
            cfg.showHudIndicator = true;
            cfg.hudPosition = this.draft.hudPosition;
            cfg.hudX = this.draft.hudX;
            cfg.hudY = this.draft.hudY;
            cfg.hudOnlyWhenSprinting = this.draft.hudOnlyWhenSprinting;
            cfg.hudBackground = this.draft.hudBackground;
            cfg.hudCustomText = this.draft.getHudCustomText();
            SimpleAutoSprintConfig.save();
            this.onClose();
        }).bounds(x + 123, y + 50, 117, 20).build());
    }

    private Component previewLabel() {
        String custom = this.draft.getHudCustomText();
        return custom.isEmpty() ? Component.translatable("hud.simpleautosprint.sprinting") : Component.literal(custom);
    }

    private int[] computeBox(Component label) {
        int padX = this.draft.hudBackground ? 4 : 2;
        int padY = this.draft.hudBackground ? 2 : 1;
        int w = this.font.width(label) + padX * 2;
        int h = 9 + padY * 2;
        int bx = this.draft.resolveHudX(this.width, w);
        int by = this.draft.resolveHudY(this.height, h);
        return new int[]{bx, by, w, h, padX, padY};
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        graphics.centeredText(
            this.font,
            Component.translatable("ui.simpleautosprint.hud_drag_hint"),
            this.width / 2,
            Math.max(12, this.height - 102),
            0xFFD4D4D8
        );

        Component label = this.previewLabel();
        int[] box = this.computeBox(label);
        int bx = box[0];
        int by = box[1];
        int bw = box[2];
        int bh = box[3];
        int padX = box[4];
        int padY = box[5];

        if (this.draft.hudBackground) {
            graphics.fill(bx, by, bx + bw, by + bh, 0x70000000);
        }
        boolean hover = this.dragging || (mouseX >= bx - 2 && mouseX <= bx + bw + 2 && mouseY >= by - 2 && mouseY <= by + bh + 2);
        int border = hover ? 0xFFFFFFFF : 0x88FFFFFF;
        graphics.fill(bx - 1, by - 1, bx + bw + 1, by, border);
        graphics.fill(bx - 1, by + bh, bx + bw + 1, by + bh + 1, border);
        graphics.fill(bx - 1, by, bx, by + bh, border);
        graphics.fill(bx + bw, by, bx + bw + 1, by + bh, border);

        graphics.text(this.font, label, bx + padX, by + padY + 1, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.button() == 0) {
            int[] box = this.computeBox(this.previewLabel());
            double mx = event.x();
            double my = event.y();
            if (mx >= box[0] - 2 && mx <= box[0] + box[2] + 2 && my >= box[1] - 2 && my <= box[1] + box[3] + 2) {
                this.dragging = true;
                this.dragOffsetX = (int) Math.round(mx) - box[0];
                this.dragOffsetY = (int) Math.round(my) - box[1];
                return true;
            }
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.dragging && event.button() == 0) {
            int[] box = this.computeBox(this.previewLabel());
            int newX = (int) Math.round(event.x()) - this.dragOffsetX;
            int newY = (int) Math.round(event.y()) - this.dragOffsetY;
            this.draft.setHudCoords(newX, newY, this.width, this.height, box[2], box[3]);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.dragging && event.button() == 0) {
            this.dragging = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }
}
