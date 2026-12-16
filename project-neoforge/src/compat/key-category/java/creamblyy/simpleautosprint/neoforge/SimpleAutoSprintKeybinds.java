// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class SimpleAutoSprintKeybinds {
    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
        "key.simpleautosprint.toggle",
        InputConstants.UNKNOWN.getValue(),
        KeyMapping.Category.MOVEMENT
    );

    private SimpleAutoSprintKeybinds() {
    }
}
