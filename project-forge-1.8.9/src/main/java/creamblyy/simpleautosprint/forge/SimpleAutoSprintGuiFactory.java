// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;

import java.util.Collections;
import java.util.Set;

public class SimpleAutoSprintGuiFactory implements IModGuiFactory {
    @Override
    public void initialize(Minecraft minecraftInstance) {
    }

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return SimpleAutoSprintConfigGui.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return Collections.emptySet();
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class SimpleAutoSprintConfigGui extends GuiConfig {
        public SimpleAutoSprintConfigGui(GuiScreen parentScreen) {
            super(
                parentScreen,
                new ConfigElement(SimpleAutoSprintForge.config.getCategory(Configuration.CATEGORY_GENERAL)).getChildElements(),
                SimpleAutoSprintForge.MODID,
                false,
                false,
                "SimpleAutoSprint Settings"
            );
        }
    }
}
