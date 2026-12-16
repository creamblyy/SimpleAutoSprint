// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.bta;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class SimpleAutoSprintBTA implements ModInitializer {
    @Override
    public void onInitialize() {
        SimpleAutoSprintConfig.load(FabricLoader.getInstance().getConfigDir().toFile());
    }
}
