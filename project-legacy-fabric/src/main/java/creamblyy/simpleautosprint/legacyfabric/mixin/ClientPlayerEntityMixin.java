// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.legacyfabric.mixin;

import creamblyy.simpleautosprint.legacyfabric.SimpleAutoSprintConfig;
import creamblyy.simpleautosprint.legacyfabric.SprintHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Inject(method = "tickMovement", at = @At("TAIL"))
    private void simpleautosprint$onTickMovement(CallbackInfo ci) {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled) {
            return;
        }
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.currentScreen != null) {
            return;
        }
        if (SprintHelper.canSprint(self)) {
            self.setSprinting(true);
        }
    }
}
