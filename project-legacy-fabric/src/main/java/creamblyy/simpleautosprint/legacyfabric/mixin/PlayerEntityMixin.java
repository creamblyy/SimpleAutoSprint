// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.legacyfabric.mixin;

import creamblyy.simpleautosprint.legacyfabric.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.legacyfabric.SprintHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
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
        if ((Object) this instanceof ClientPlayerEntity) {
            ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
            if (SprintHelper.canSprint(self)) {
                self.setSprinting(true);
            }
        }
    }
}
