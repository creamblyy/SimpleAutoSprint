// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ornithe;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.effect.StatusEffect;

public final class SprintHelper {
    private SprintHelper() {
    }

    public static boolean canSprint(LocalClientPlayerEntity player) {
        if (player.input == null || player.input.movementForward <= 0.0F) {
            return false;
        }
        if (player.getHungerManager().getFoodLevel() <= 6 && !player.abilities.canFly) {
            return false;
        }
        if (player.isUsingItem() || player.isSneaking() || player.vehicle != null) {
            return false;
        }
        if (player.hasStatusEffect(StatusEffect.BLINDNESS)) {
            return false;
        }
        boolean onLadder = player.isClimbing();
        if (!SimpleAutoSprintConfig.keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!SimpleAutoSprintConfig.keepSprintInWater && player.isInWater()) {
            return false;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintConfig.keepSprintOnLadders
            : SimpleAutoSprintConfig.keepSprintOnCollision;
        if (!ignoreCollision && player.collidingHorizontally) {
            return false;
        }
        return true;
    }
}
