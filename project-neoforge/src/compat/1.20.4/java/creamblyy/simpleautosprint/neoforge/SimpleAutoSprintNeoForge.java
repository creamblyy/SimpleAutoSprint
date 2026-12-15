// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.neoforge;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.ConfigScreenHandler;

@Mod("simpleautosprint")
public class SimpleAutoSprintNeoForge {
    public SimpleAutoSprintNeoForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            SimpleAutoSprintConfig.register();
            ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> SimpleAutoSprintConfig.createScreen(parent))
            );
        }
    }
}
