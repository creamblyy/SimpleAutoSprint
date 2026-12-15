// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.potion.Effects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("simpleautosprint")
public class SimpleAutoSprintForge {
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue AUTO_SPRINT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue KEEP_SPRINT_AFTER_ATTACK;
    public static final ForgeConfigSpec.BooleanValue KEEP_SPRINT_ON_LADDERS;
    public static final ForgeConfigSpec.BooleanValue KEEP_SPRINT_IN_WATER;
    public static final ForgeConfigSpec.BooleanValue KEEP_SPRINT_ON_COLLISION;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("general");
        AUTO_SPRINT_ENABLED = b.comment("Automatically sprint when moving forward")
            .define("isAutoSprintEnabled", true);
        KEEP_SPRINT_AFTER_ATTACK = b.comment("Prevent sprint from being reset when attacking")
            .define("keepSprintAfterAttack", true);
        KEEP_SPRINT_ON_LADDERS = b.comment("Maintain sprint while climbing ladders")
            .define("keepSprintOnLadders", true);
        KEEP_SPRINT_IN_WATER = b.comment("Maintain sprint while in water")
            .define("keepSprintInWater", true);
        KEEP_SPRINT_ON_COLLISION = b.comment("Prevent sprint from being reset when hitting a wall")
            .define("keepSprintOnCollision", true);
        b.pop();
        CLIENT_SPEC = b.build();
    }

    public SimpleAutoSprintForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC, "simpleautosprint-client.toml");
            MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
            MinecraftForge.EVENT_BUS.addListener(this::onAttack);
        }
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !AUTO_SPRINT_ENABLED.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.screen != null) {
            return;
        }
        if (canSprint(mc, player)) {
            player.setSprinting(true);
        }
    }

    private void onAttack(AttackEntityEvent event) {
        if (!AUTO_SPRINT_ENABLED.get() || !KEEP_SPRINT_AFTER_ATTACK.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player != null && event.getPlayer() == player && canSprint(mc, player)) {
            player.setSprinting(true);
        }
    }

    private boolean canSprint(Minecraft mc, ClientPlayerEntity player) {
        if (player.input == null || player.input.forwardImpulse <= 0.0F) {
            return false;
        }
        if ((float) player.getFoodData().getFoodLevel() <= 6.0F && !player.abilities.mayfly) {
            return false;
        }
        if (player.isUsingItem() || mc.options.keySneak.isDown() || player.isFallFlying() || player.isPassenger()) {
            return false;
        }
        if (player.hasEffect(Effects.BLINDNESS)) {
            return false;
        }
        boolean onLadder = player.onLadder();
        if (!KEEP_SPRINT_ON_LADDERS.get() && onLadder) {
            return false;
        }
        if (!KEEP_SPRINT_IN_WATER.get() && player.isInWater()) {
            return false;
        }
        boolean ignoreCollision = onLadder ? KEEP_SPRINT_ON_LADDERS.get() : KEEP_SPRINT_ON_COLLISION.get();
        if (!ignoreCollision && player.horizontalCollision) {
            return false;
        }
        return true;
    }
}
