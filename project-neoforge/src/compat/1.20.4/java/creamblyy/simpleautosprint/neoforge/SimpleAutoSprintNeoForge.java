// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.neoforge;

import creamblyy.simpleautosprint.config.ClothConfigScreenFactory;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.ConfigScreenHandler;

@Mod("simpleautosprint")
public class SimpleAutoSprintNeoForge {
    public SimpleAutoSprintNeoForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            SimpleAutoSprintConfig.load(FMLPaths.CONFIGDIR.get().resolve("simpleautosprint.json").toFile());
            if (ModList.get().isLoaded("cloth_config")) {
                ModLoadingContext.get().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> ClothConfigScreenFactory.create(parent))
                );
            }
        }
    }
}
