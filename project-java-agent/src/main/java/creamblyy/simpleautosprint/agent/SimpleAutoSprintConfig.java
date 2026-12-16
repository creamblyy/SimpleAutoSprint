// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.agent;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public final class SimpleAutoSprintConfig {
    public static boolean isAutoSprintEnabled = true;
    public static boolean keepSprintAfterAttack = true;
    public static boolean keepSprintOnLadders = true;
    public static boolean keepSprintInWater = true;
    public static boolean keepSprintOnCollision = true;

    private SimpleAutoSprintConfig() {
    }

    public static void load(File configDir) {
        File file = new File(configDir, "simpleautosprint.properties");
        Properties props = new Properties();
        if (file.exists()) {
            try (FileInputStream in = new FileInputStream(file)) {
                props.load(in);
            } catch (IOException ignored) {
            }
        }
        isAutoSprintEnabled = Boolean.parseBoolean(props.getProperty("isAutoSprintEnabled", "true"));
        keepSprintAfterAttack = Boolean.parseBoolean(props.getProperty("keepSprintAfterAttack", "true"));
        keepSprintOnLadders = Boolean.parseBoolean(props.getProperty("keepSprintOnLadders", "true"));
        keepSprintInWater = Boolean.parseBoolean(props.getProperty("keepSprintInWater", "true"));
        keepSprintOnCollision = Boolean.parseBoolean(props.getProperty("keepSprintOnCollision", "true"));

        if (!file.exists()) {
            save(file);
        }
    }

    private static void save(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        Properties props = new Properties();
        props.setProperty("isAutoSprintEnabled", Boolean.toString(isAutoSprintEnabled));
        props.setProperty("keepSprintAfterAttack", Boolean.toString(keepSprintAfterAttack));
        props.setProperty("keepSprintOnLadders", Boolean.toString(keepSprintOnLadders));
        props.setProperty("keepSprintInWater", Boolean.toString(keepSprintInWater));
        props.setProperty("keepSprintOnCollision", Boolean.toString(keepSprintOnCollision));
        try (FileOutputStream out = new FileOutputStream(file)) {
            props.store(out, "SimpleAutoSprint configuration (Java Agent 1.12.2)");
        } catch (IOException ignored) {
        }
    }
}
