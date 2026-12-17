// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ui;

import com.mojang.blaze3d.matrix.MatrixStack;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class HudEditorScreen extends Screen {
    private final SimpleAutoSprintScreen parent;
    private final SimpleAutoSprintConfig draft;

    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    private TextFieldWidget textBox;

    public HudEditorScreen(SimpleAutoSprintScreen parent) {
        super(new TranslationTextComponent("ui.simpleautosprint.hud_editor_title"));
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

        this.textBox = new TextFieldWidget(this.font, x, y, panelW, 20, new TranslationTextComponent("ui.simpleautosprint.hud_text"));
        this.textBox.setMaxLength(32);
        this.textBox.setValue(this.draft.getHudCustomText());
        this.textBox.setResponder(s -> this.draft.hudCustomText = s);
        this.addButton(this.textBox);

        this.addButton(new Button(x, y + 25, 138, 20,
            SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_only_sprinting", this.draft.hudOnlyWhenSprinting),
            b -> {
                this.draft.hudOnlyWhenSprinting = !this.draft.hudOnlyWhenSprinting;
                b.setMessage(SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_only_sprinting", this.draft.hudOnlyWhenSprinting));
            }
        ));

        this.addButton(new Button(x + 144, y + 25, 96, 20,
            SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_background", this.draft.hudBackground),
            b -> {
                this.draft.hudBackground = !this.draft.hudBackground;
                b.setMessage(SimpleAutoSprintScreen.toggle("ui.simpleautosprint.hud_background", this.draft.hudBackground));
            }
        ));

        this.addButton(new Button(x, y + 50, 117, 20, new TranslationTextComponent("ui.simpleautosprint.reset_pos"), b -> {
            this.draft.resetHudPosition();
        }));

        this.addButton(new Button(x + 123, y + 50, 117, 20, DialogTexts.GUI_DONE, b -> {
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
        }));
    }

    private ITextComponent previewLabel() {
        String custom = this.draft.getHudCustomText();
        return custom.isEmpty() ? new TranslationTextComponent("hud.simpleautosprint.sprinting") : new StringTextComponent(custom);
    }

    private int[] computeBox(ITextComponent label) {
        int padX = this.draft.hudBackground ? 4 : 2;
        int padY = this.draft.hudBackground ? 2 : 1;
        int w = this.font.width(label) + padX * 2;
        int h = 9 + padY * 2;
        int bx = this.draft.resolveHudX(this.width, w);
        int by = this.draft.resolveHudY(this.height, h);
        return new int[]{bx, by, w, h, padX, padY};
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTick);
        drawCenteredString(
            matrixStack,
            this.font,
            new TranslationTextComponent("ui.simpleautosprint.hud_drag_hint"),
            this.width / 2,
            Math.max(12, this.height - 102),
            0xFFD4D4D8
        );

        ITextComponent label = this.previewLabel();
        int[] box = this.computeBox(label);
        int bx = box[0];
        int by = box[1];
        int bw = box[2];
        int bh = box[3];
        int padX = box[4];
        int padY = box[5];

        if (this.draft.hudBackground) {
            fill(matrixStack, bx, by, bx + bw, by + bh, 0x70000000);
        }
        boolean hover = this.dragging || (mouseX >= bx - 2 && mouseX <= bx + bw + 2 && mouseY >= by - 2 && mouseY <= by + bh + 2);
        int border = hover ? 0xFFFFFFFF : 0x88FFFFFF;
        fill(matrixStack, bx - 1, by - 1, bx + bw + 1, by, border);
        fill(matrixStack, bx - 1, by + bh, bx + bw + 1, by + bh + 1, border);
        fill(matrixStack, bx - 1, by, bx, by + bh, border);
        fill(matrixStack, bx + bw, by, bx + bw + 1, by + bh, border);

        this.font.drawShadow(matrixStack, label, (float) (bx + padX), (float) (by + padY + 1), 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int[] box = this.computeBox(this.previewLabel());
            if (mouseX >= box[0] - 2 && mouseX <= box[0] + box[2] + 2 && mouseY >= box[1] - 2 && mouseY <= box[1] + box[3] + 2) {
                this.dragging = true;
                this.dragOffsetX = (int) Math.round(mouseX) - box[0];
                this.dragOffsetY = (int) Math.round(mouseY) - box[1];
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && button == 0) {
            int[] box = this.computeBox(this.previewLabel());
            int newX = (int) Math.round(mouseX) - this.dragOffsetX;
            int newY = (int) Math.round(mouseY) - this.dragOffsetY;
            this.draft.setHudCoords(newX, newY, this.width, this.height, box[2], box[3]);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.dragging && button == 0) {
            this.dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
