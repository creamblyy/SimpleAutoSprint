// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.potion.Effects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/player/ClientPlayerEntity;isSprinting()Z", ordinal = 0))
    private void simpleautosprint$autoSprint(CallbackInfo ci) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.isAutoSprintEnabled) {
            return;
        }
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (!config.sprintWhileFlying && player.abilities.flying) { return; }
        if (player.isSprinting() || !simpleautosprint$canMaintainSprint(player)) {
            return;
        }
        boolean onLadder = player.onClimbable();
        if (!config.keepSprintOnLadders && onLadder) {
            return;
        }
        if (!config.keepSprintInWater && player.isInWater()) {
            return;
        }
        boolean ignoreCollision = onLadder ? config.keepSprintOnLadders : config.keepSprintOnCollision;
        if (!ignoreCollision && player.horizontalCollision) {
            return;
        }
        player.setSprinting(true);
    }

    @Redirect(
        method = "aiStep",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/player/ClientPlayerEntity;setSprinting(Z)V")
    )
    private void simpleautosprint$keepSprintInAiStep(ClientPlayerEntity player, boolean sprinting) {
        if (sprinting) {
            player.setSprinting(true);
            return;
        }
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config != null && config.isAutoSprintEnabled && simpleautosprint$canMaintainSprint(player)) {
            boolean onLadder = player.onClimbable();
            boolean allowLadder = !onLadder || config.keepSprintOnLadders;
            boolean allowWater = !player.isInWater() || config.keepSprintInWater;
            boolean ignoreCollision = onLadder ? config.keepSprintOnLadders : config.keepSprintOnCollision;
            boolean allowCollision = ignoreCollision || !player.horizontalCollision;
            if (allowLadder && allowWater && allowCollision) {
                return;
            }
        }
        player.setSprinting(false);
    }

    @Unique
    private boolean simpleautosprint$canMaintainSprint(ClientPlayerEntity player) {
        return player.input.hasForwardImpulse()
            && ((float) player.getFoodData().getFoodLevel() > 6.0F || player.abilities.mayfly)
            && !player.isUsingItem()
            && !player.isCrouching()
            && !player.isFallFlying()
            && !player.isPassenger()
            && !player.hasEffect(Effects.BLINDNESS);
    }
}
