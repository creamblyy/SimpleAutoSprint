// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.forge.SimpleAutoSprintKeybinds;
import net.minecraft.client.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(GameSettings.class)
public abstract class OptionsMixin {
    @Mutable
    @Shadow
    @Final
    public KeyBinding[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void simpleautosprint$registerKeybind(CallbackInfo ci) {
        for (KeyBinding existing : this.keyMappings) {
            if (existing == SimpleAutoSprintKeybinds.TOGGLE_KEY) {
                return;
            }
        }
        KeyBinding[] updated = Arrays.copyOf(this.keyMappings, this.keyMappings.length + 1);
        updated[this.keyMappings.length] = SimpleAutoSprintKeybinds.TOGGLE_KEY;
        this.keyMappings = updated;
    }
}
