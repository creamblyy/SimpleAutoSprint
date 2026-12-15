// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
    @Redirect(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V")
    )
    private void simpleautosprint$keepSprintOnAttack(PlayerEntity instance, boolean sprinting) {
        if (sprinting) {
            instance.setSprinting(true);
            return;
        }
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config != null && config.isAutoSprintEnabled && config.keepSprintAfterAttack && instance instanceof ClientPlayerEntity) {
            ClientPlayerEntity localPlayer = (ClientPlayerEntity) instance;
            if (localPlayer.isSprinting() && localPlayer.input.hasForwardImpulse()) {
                return;
            }
        }
        instance.setSprinting(false);
    }
}
