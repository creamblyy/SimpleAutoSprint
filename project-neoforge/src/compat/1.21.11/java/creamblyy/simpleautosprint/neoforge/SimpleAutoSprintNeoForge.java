// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.neoforge;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "simpleautosprint", dist = Dist.CLIENT)
public class SimpleAutoSprintNeoForge {
    public SimpleAutoSprintNeoForge(ModContainer container) {
        SimpleAutoSprintConfig.register();
        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (modContainer, parent) -> SimpleAutoSprintConfig.createScreen(parent)
        );
    }
}
