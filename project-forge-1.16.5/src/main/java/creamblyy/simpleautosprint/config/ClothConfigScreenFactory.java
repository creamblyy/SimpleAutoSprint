// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.config;

import java.util.Locale;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.TranslationTextComponent;

public final class ClothConfigScreenFactory {
    private ClothConfigScreenFactory() {
    }

    public static Screen create(Screen parent) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(new TranslationTextComponent("text.autoconfig.simpleautosprint.title"))
            .setSavingRunnable(SimpleAutoSprintConfig::save);

        ConfigCategory general = builder.getOrCreateCategory(new TranslationTextComponent("text.autoconfig.simpleautosprint.title"));
        ConfigEntryBuilder eb = builder.entryBuilder();

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.isAutoSprintEnabled"),
                config.isAutoSprintEnabled)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.isAutoSprintEnabled.@Tooltip"))
            .setSaveConsumer(val -> config.isAutoSprintEnabled = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintAfterAttack"),
                config.keepSprintAfterAttack)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintAfterAttack.@Tooltip"))
            .setSaveConsumer(val -> config.keepSprintAfterAttack = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintOnLadders"),
                config.keepSprintOnLadders)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintOnLadders.@Tooltip"))
            .setSaveConsumer(val -> config.keepSprintOnLadders = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintInWater"),
                config.keepSprintInWater)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintInWater.@Tooltip"))
            .setSaveConsumer(val -> config.keepSprintInWater = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintOnCollision"),
                config.keepSprintOnCollision)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.keepSprintOnCollision.@Tooltip"))
            .setSaveConsumer(val -> config.keepSprintOnCollision = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.sprintWhileFlying"),
                config.sprintWhileFlying)
            .setDefaultValue(true)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.sprintWhileFlying.@Tooltip"))
            .setSaveConsumer(val -> config.sprintWhileFlying = val)
            .build());

        general.addEntry(eb.startBooleanToggle(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.showHudIndicator"),
                config.showHudIndicator)
            .setDefaultValue(false)
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.showHudIndicator.@Tooltip"))
            .setSaveConsumer(val -> config.showHudIndicator = val)
            .build());

        general.addEntry(eb.startEnumSelector(
                new TranslationTextComponent("text.autoconfig.simpleautosprint.option.hudPosition"),
                SimpleAutoSprintConfig.HudPosition.class,
                config.getHudPosition())
            .setDefaultValue(SimpleAutoSprintConfig.HudPosition.TOP_LEFT)
            .setEnumNameProvider(pos -> new TranslationTextComponent("text.autoconfig.simpleautosprint.option.hudPosition." + pos.name().toLowerCase(Locale.ROOT)))
            .setTooltip(new TranslationTextComponent("text.autoconfig.simpleautosprint.option.hudPosition.@Tooltip"))
            .setSaveConsumer(val -> config.hudPosition = val)
            .build());

        return builder.build();
    }
}
