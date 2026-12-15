// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Tooltip;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.minecraft.client.gui.screens.Screen;

@Config(name = "simpleautosprint")
public class SimpleAutoSprintConfig implements ConfigData {
    private static volatile boolean registered = false;

    @Tooltip
    public boolean isAutoSprintEnabled = true;

    @Tooltip
    public boolean keepSprintAfterAttack = true;

    @Tooltip
    public boolean keepSprintOnLadders = true;

    @Tooltip
    public boolean keepSprintInWater = true;

    @Tooltip
    public boolean keepSprintOnCollision = true;

    public static SimpleAutoSprintConfig getInstance() {
        return !registered ? null : AutoConfig.getConfigHolder(SimpleAutoSprintConfig.class).getConfig();
    }

    public static Screen createScreen(Screen parent) {
        return AutoConfigClient.getConfigScreen(SimpleAutoSprintConfig.class, parent).get();
    }

    public static void register() {
        if (!registered) {
            AutoConfig.register(SimpleAutoSprintConfig.class, GsonConfigSerializer::new);
            registered = true;
        }
    }
}
