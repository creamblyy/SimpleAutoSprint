// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.ornithe.mixin;

import creamblyy.simpleautosprint.ornithe.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.ornithe.SprintHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalClientPlayerEntity.class)
public abstract class LocalClientPlayerEntityMixin {
    @Inject(method = "serverTickAi", at = @At("TAIL"))
    private void simpleautosprint$onTickAi(CallbackInfo ci) {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled) {
            return;
        }
        LocalClientPlayerEntity self = (LocalClientPlayerEntity) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.screen != null) {
            return;
        }
        if (SprintHelper.canSprint(self)) {
            self.setSprinting(true);
        }
    }
}
