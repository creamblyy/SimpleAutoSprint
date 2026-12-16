// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSprinting()Z", ordinal = 0))
    private void simpleautosprint$autoSprint(CallbackInfo ci) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.isAutoSprintEnabled) {
            return;
        }
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (!config.sprintWhileFlying && player.getAbilities().flying) { return; }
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
        if (!ignoreCollision && player.horizontalCollision && !player.minorHorizontalCollision) {
            return;
        }
        player.setSprinting(true);
    }

    @Redirect(
        method = "aiStep",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;setSprinting(Z)V")
    )
    private void simpleautosprint$keepSprintInAiStep(LocalPlayer player, boolean sprinting) {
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
            boolean allowCollision = ignoreCollision || !player.horizontalCollision || player.minorHorizontalCollision;
            if (allowLadder && allowWater && allowCollision) {
                return;
            }
        }
        player.setSprinting(false);
    }

    @Unique
    private boolean simpleautosprint$canMaintainSprint(LocalPlayer player) {
        return player.input.hasForwardImpulse()
            && ((float) player.getFoodData().getFoodLevel() > 6.0F || player.getAbilities().mayfly)
            && !player.isUsingItem()
            && !player.isCrouching()
            && !player.isFallFlying()
            && !player.isPassenger()
            && !player.hasEffect(MobEffects.BLINDNESS);
    }
}
