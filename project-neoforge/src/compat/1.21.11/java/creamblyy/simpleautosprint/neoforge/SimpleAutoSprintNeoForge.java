// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.neoforge;

import creamblyy.simpleautosprint.config.ClothConfigScreenFactory;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "simpleautosprint", dist = Dist.CLIENT)
public class SimpleAutoSprintNeoForge {
    public SimpleAutoSprintNeoForge(ModContainer container) {
        SimpleAutoSprintConfig.load(FMLPaths.CONFIGDIR.get().resolve("simpleautosprint.json").toFile());
        if (ModList.get().isLoaded("cloth_config")) {
            container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parent) -> ClothConfigScreenFactory.create(parent)
            );
        }
    }
}
