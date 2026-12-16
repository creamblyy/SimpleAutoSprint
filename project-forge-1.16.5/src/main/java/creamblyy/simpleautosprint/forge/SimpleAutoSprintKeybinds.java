// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;

public final class SimpleAutoSprintKeybinds {
    public static final KeyBinding TOGGLE_KEY = new KeyBinding(
        "key.simpleautosprint.toggle",
        InputMappings.UNKNOWN.getValue(),
        "key.categories.movement"
    );

    private SimpleAutoSprintKeybinds() {
    }
}
