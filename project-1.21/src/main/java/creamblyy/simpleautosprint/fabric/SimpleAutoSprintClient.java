// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.fabric;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class SimpleAutoSprintClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SimpleAutoSprintConfig.load(
            FabricLoader.getInstance().getConfigDir().resolve("simpleautosprint.json").toFile()
        );
    }
}
