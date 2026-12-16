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

    public static SimpleAutoSprintConfig getInstance() {
        return instance;
    }

    public static void load(File file) {
        configFile = file;
        if (file != null && file.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                SimpleAutoSprintConfig loaded = GSON.fromJson(reader, SimpleAutoSprintConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception ignored) {
            }
        }
        save();
    }

    public static void save() {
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
