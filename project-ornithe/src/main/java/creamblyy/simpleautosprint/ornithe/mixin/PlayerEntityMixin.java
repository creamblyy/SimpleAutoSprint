// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ornithe.mixin;

import creamblyy.simpleautosprint.ornithe.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.ornithe.SprintHelper;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "attack", at = @At("TAIL"))
    private void simpleautosprint$onAttack(Entity target, CallbackInfo ci) {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled || !SimpleAutoSprintConfig.keepSprintAfterAttack) {
            return;
        }
        if ((Object) this instanceof LocalClientPlayerEntity) {
            LocalClientPlayerEntity self = (LocalClientPlayerEntity) (Object) this;
            if (SprintHelper.canSprint(self)) {
                self.setSprinting(true);
            }
        }
    }
}
