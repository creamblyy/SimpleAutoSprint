// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.mixin;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    @Shadow
    public ClientInput input;

    @Shadow
    protected abstract boolean canStartSprinting();

    @Shadow
    protected abstract boolean isSprintingPossible(boolean allowInShallowWater);

    @ModifyVariable(method = "isSprintingPossible", at = @At("HEAD"), argsOnly = true)
    private boolean simpleautosprint$allowShallowWater(boolean allowInShallowWater) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        return config != null && config.isAutoSprintEnabled && config.keepSprintInWater ? true : allowInShallowWater;
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSprinting()Z", ordinal = 0))
    private void simpleautosprint$autoSprint(CallbackInfo ci) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.isAutoSprintEnabled) {
            return;
        }
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (!config.sprintWhileFlying && player.getAbilities().flying) {
            return;
        }
        if (!this.canStartSprinting()) {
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
        if (ignoreCollision || !player.horizontalCollision || player.minorHorizontalCollision) {
            player.setSprinting(true);
        }
    }

    @Inject(method = "shouldStopRunSprinting", at = @At("HEAD"), cancellable = true)
    private void simpleautosprint$keepSprintOnCollisionOrLadder(CallbackInfoReturnable<Boolean> cir) {
        SimpleAutoSprintConfig config = SimpleAutoSprintConfig.getInstance();
        if (config == null || !config.isAutoSprintEnabled) {
            return;
        }
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (!config.sprintWhileFlying && player.getAbilities().flying) {
            cir.setReturnValue(true);
            return;
        }
        boolean onLadder = player.onClimbable();
        if (!config.keepSprintOnLadders && onLadder) {
            cir.setReturnValue(true);
            return;
        }
        if (!config.keepSprintInWater && player.isInWater()) {
            return;
        }
        boolean ignoreCollision = onLadder ? config.keepSprintOnLadders : config.keepSprintOnCollision;
        if (ignoreCollision) {
            cir.setReturnValue(!this.isSprintingPossible(player.getAbilities().flying) || !this.input.hasForwardImpulse());
        }
    }
}
