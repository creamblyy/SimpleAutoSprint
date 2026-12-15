// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public class PlayerEntityMixin {
    @Redirect(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V")
    )
    private void simpleautosprint$keepSprintOnAttack(Player instance, boolean sprinting) {
        if (sprinting) {
            instance.setSprinting(true);
            return;
        }
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config != null && config.isAutoSprintEnabled && config.keepSprintAfterAttack && instance instanceof LocalPlayer) {
            LocalPlayer localPlayer = (LocalPlayer) instance;
            if (localPlayer.isSprinting() && localPlayer.input.hasForwardImpulse()) {
                return;
            }
        }
        instance.setSprinting(false);
    }
}
