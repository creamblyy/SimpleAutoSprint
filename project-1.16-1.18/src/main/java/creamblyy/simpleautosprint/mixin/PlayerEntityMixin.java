// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerEntityMixin {
    @WrapWithCondition(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V")
    )
    private boolean simpleautosprint$keepSprintOnAttack(Player instance, boolean sprinting) {
        if (sprinting) {
            return true;
        }
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.isAutoSprintEnabled || !config.keepSprintAfterAttack) {
            return true;
        }
        if (!(instance instanceof LocalPlayer)) {
            return true;
        }
        LocalPlayer localPlayer = (LocalPlayer) instance;
        return !localPlayer.isSprinting() || !localPlayer.input.hasForwardImpulse();
    }
}
