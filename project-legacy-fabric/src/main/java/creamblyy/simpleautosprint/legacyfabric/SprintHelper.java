// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.legacyfabric;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.ClientPlayerEntity;

public final class SprintHelper {
    private SprintHelper() {
    }

    public static boolean canSprint(ClientPlayerEntity player) {
        if (player.input == null || player.input.movementForward <= 0.0F) {
            return false;
        }
        if (player.getHungerManager().getFoodLevel() <= 6 && !player.abilities.allowFlying) {
            return false;
        }
        if (player.isUsingItem() || player.isSneaking() || player.hasVehicle()) {
            return false;
        }
        if (player.hasStatusEffect(StatusEffect.BLINDNESS)) {
            return false;
        }
        boolean onLadder = player.isClimbing();
        if (!SimpleAutoSprintConfig.keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!SimpleAutoSprintConfig.keepSprintInWater && player.isTouchingWater()) {
            return false;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintConfig.keepSprintOnLadders
            : SimpleAutoSprintConfig.keepSprintOnCollision;
        if (!ignoreCollision && player.horizontalCollision) {
            return false;
        }
        return true;
    }
}
