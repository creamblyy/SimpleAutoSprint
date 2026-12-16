// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import creamblyy.simpleautosprint.config.ClothConfigScreenFactory;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod("simpleautosprint")
public class SimpleAutoSprintForge {
    public SimpleAutoSprintForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            SimpleAutoSprintConfig.load(FMLPaths.CONFIGDIR.get().resolve("simpleautosprint.json").toFile());
            if (ModList.get().isLoaded("cloth_config") || ModList.get().isLoaded("cloth-config")) {
                ModLoadingContext.get().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> ClothConfigScreenFactory.create(parent))
                );
            }
        }
    }
}
