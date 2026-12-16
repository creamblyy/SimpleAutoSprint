// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.bta.mixin;

import creamblyy.simpleautosprint.bta.SimpleAutoSprintConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerLocal.class, remap = false)
public abstract class PlayerLocalMixin {
    @Inject(method = "onLivingUpdate", at = @At("TAIL"))
    private void simpleautosprint$onLivingUpdate(CallbackInfo ci) {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.currentScreen != null) {
            return;
        }
        PlayerLocal self = (PlayerLocal) (Object) this;
        if (self.input == null || self.input.moveForward <= 0.0F) {
            return;
        }
        if (self.input.sneak || self.isSneaking() || self.isPassenger()) {
            return;
        }
        boolean onLadder = self.canClimb();
        if (!SimpleAutoSprintConfig.keepSprintOnLadders && onLadder) {
            return;
        }
        if (!SimpleAutoSprintConfig.keepSprintInWater && self.isInWater()) {
            return;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintConfig.keepSprintOnLadders
            : SimpleAutoSprintConfig.keepSprintOnCollision;
        if (!ignoreCollision && self.horizontalCollision) {
            return;
        }
        self.setSprinting(true);
    }
}
