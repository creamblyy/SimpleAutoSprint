// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.babric.mixin;

import creamblyy.simpleautosprint.babric.SimpleAutoSprintConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyArg(
        method = "method_945(FF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;method_1324(FFF)V"),
        index = 2
    )
    private float simpleautosprint$imitateSprintSpeed(float speed) {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled || !((Object) this instanceof ClientPlayerEntity)) {
            return speed;
        }
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (player.field_161 == null || player.field_161.field_2533 <= 0.0F) {
            return speed;
        }
        if (player.field_161.field_2536 || player.field_1595 != null) {
            return speed;
        }
        boolean onLadder = player.method_932();
        if (!SimpleAutoSprintConfig.keepSprintOnLadders && onLadder) {
            return speed;
        }
        if (!SimpleAutoSprintConfig.keepSprintInWater && player.method_1334()) {
            return speed;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintConfig.keepSprintOnLadders
            : SimpleAutoSprintConfig.keepSprintOnCollision;
        if (!ignoreCollision && player.field_1624) {
            return speed;
        }
        return speed * SimpleAutoSprintConfig.sprintSpeedMultiplier;
    }
}
