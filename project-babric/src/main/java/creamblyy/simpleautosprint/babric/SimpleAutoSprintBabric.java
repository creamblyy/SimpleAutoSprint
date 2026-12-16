// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.babric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class SimpleAutoSprintBabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SimpleAutoSprintConfig.load(FabricLoader.getInstance().getConfigDir().toFile());
    }
}
