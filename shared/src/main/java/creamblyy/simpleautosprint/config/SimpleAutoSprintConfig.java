// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public class SimpleAutoSprintConfig {
    public enum HudPosition {
        TOP_LEFT,
        TOP_RIGHT
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile SimpleAutoSprintConfig instance = new SimpleAutoSprintConfig();
    private static volatile File configFile;

    public boolean isAutoSprintEnabled = true;
    public boolean keepSprintAfterAttack = true;
    public boolean keepSprintOnLadders = true;
    public boolean keepSprintInWater = true;
    public boolean keepSprintOnCollision = true;
    public boolean sprintWhileFlying = true;
    public boolean showHudIndicator = false;
    public HudPosition hudPosition = HudPosition.TOP_LEFT;
    public float hudX = -1.0F;
    public float hudY = -1.0F;
    public boolean hudOnlyWhenSprinting = false;
    public boolean hudBackground = true;
    public String hudCustomText = "";

    public static SimpleAutoSprintConfig getInstance() {
        return instance;
    }

    public HudPosition getHudPosition() {
        return this.hudPosition != null ? this.hudPosition : HudPosition.TOP_LEFT;
    }

    public String getHudCustomText() {
        return this.hudCustomText != null ? this.hudCustomText.trim() : "";
    }

    public boolean hasCustomHudCoords() {
        return this.hudX >= 0.0F && this.hudY >= 0.0F;
    }

    public int resolveHudX(int screenWidth, int boxWidth) {
        int maxX = Math.max(2, screenWidth - boxWidth - 2);
        if (this.hasCustomHudCoords()) {
            int px = Math.round(clamp01(this.hudX) * maxX);
            return Math.max(2, Math.min(maxX, px));
        }
        if (this.getHudPosition() == HudPosition.TOP_RIGHT) {
            return Math.max(6, screenWidth - boxWidth - 6);
        }
        return 6;
    }

    public int resolveHudY(int screenHeight, int boxHeight) {
        int maxY = Math.max(2, screenHeight - boxHeight - 2);
        if (this.hasCustomHudCoords()) {
            int py = Math.round(clamp01(this.hudY) * maxY);
            return Math.max(2, Math.min(maxY, py));
        }
        return 6;
    }

    public void setHudCoords(int px, int py, int screenWidth, int screenHeight, int boxWidth, int boxHeight) {
        int maxX = Math.max(1, screenWidth - boxWidth - 2);
        int maxY = Math.max(1, screenHeight - boxHeight - 2);
        int clampedX = Math.max(2, Math.min(maxX, px));
        int clampedY = Math.max(2, Math.min(maxY, py));
        this.hudX = clamp01(clampedX / (float) maxX);
        this.hudY = clamp01(clampedY / (float) maxY);
    }

    public void resetHudPosition() {
        this.hudX = -1.0F;
        this.hudY = -1.0F;
        this.hudPosition = HudPosition.TOP_LEFT;
    }

    public void normalize() {
        if (this.hudPosition == null) {
            this.hudPosition = HudPosition.TOP_LEFT;
        }
        if (this.hudCustomText == null) {
            this.hudCustomText = "";
        } else if (this.hudCustomText.length() > 32) {
            this.hudCustomText = this.hudCustomText.substring(0, 32);
        }
        if (Float.isNaN(this.hudX) || Float.isInfinite(this.hudX) || this.hudX < 0.0F) {
            this.hudX = -1.0F;
        } else if (this.hudX > 1.0F) {
            this.hudX = 1.0F;
        }
        if (Float.isNaN(this.hudY) || Float.isInfinite(this.hudY) || this.hudY < 0.0F) {
            this.hudY = -1.0F;
        } else if (this.hudY > 1.0F) {
            this.hudY = 1.0F;
        }
    }

    private static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    public static void load(File file) {
        configFile = file;
        if (file != null && file.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                SimpleAutoSprintConfig loaded = GSON.fromJson(reader, SimpleAutoSprintConfig.class);
                if (loaded != null) {
                    loaded.normalize();
                    instance = loaded;
                }
            } catch (Exception ignored) {
            }
        }
        save();
    }

    public static void save() {
        instance.normalize();
        File file = configFile;
        if (file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(instance, writer);
        } catch (Exception ignored) {
        }
    }
}
