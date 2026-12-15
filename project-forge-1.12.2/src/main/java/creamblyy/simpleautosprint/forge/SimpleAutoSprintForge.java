// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.MobEffects;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.File;

@Mod(
    modid = SimpleAutoSprintForge.MODID,
    name = "SimpleAutoSprint",
    version = "1.1.1",
    clientSideOnly = true,
    guiFactory = "creamblyy.simpleautosprint.forge.SimpleAutoSprintGuiFactory"
)
public class SimpleAutoSprintForge {
    public static final String MODID = "simpleautosprint";

    public static Configuration config;
    public static boolean isAutoSprintEnabled = true;
    public static boolean keepSprintAfterAttack = true;
    public static boolean keepSprintOnLadders = true;
    public static boolean keepSprintInWater = true;
    public static boolean keepSprintOnCollision = true;

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void preInit(FMLPreInitializationEvent event) {
        File cfgFile = new File(event.getModConfigurationDirectory(), "simpleautosprint.cfg");
        config = new Configuration(cfgFile);
        syncConfig();
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static void syncConfig() {
        isAutoSprintEnabled = config.getBoolean("isAutoSprintEnabled", Configuration.CATEGORY_GENERAL, true, "Automatically sprint when moving forward");
        keepSprintAfterAttack = config.getBoolean("keepSprintAfterAttack", Configuration.CATEGORY_GENERAL, true, "Prevent sprint from being reset when attacking");
        keepSprintOnLadders = config.getBoolean("keepSprintOnLadders", Configuration.CATEGORY_GENERAL, true, "Maintain sprint while climbing ladders");
        keepSprintInWater = config.getBoolean("keepSprintInWater", Configuration.CATEGORY_GENERAL, true, "Maintain sprint while in water");
        keepSprintOnCollision = config.getBoolean("keepSprintOnCollision", Configuration.CATEGORY_GENERAL, true, "Prevent sprint from being reset when hitting a wall");
        if (config.hasChanged()) {
            config.save();
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (MODID.equals(event.getModID())) {
            syncConfig();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isAutoSprintEnabled) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || mc.currentScreen != null) {
            return;
        }
        if (canSprint(mc, player)) {
            player.setSprinting(true);
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isAutoSprintEnabled || !keepSprintAfterAttack) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player != null && event.getEntityPlayer() == player && canSprint(mc, player)) {
            player.setSprinting(true);
        }
    }

    private boolean canSprint(Minecraft mc, EntityPlayerSP player) {
        if (player.movementInput == null || player.movementInput.moveForward <= 0.0F) {
            return false;
        }
        if ((float) player.getFoodStats().getFoodLevel() <= 6.0F && !player.capabilities.allowFlying) {
            return false;
        }
        if (player.isHandActive() || mc.gameSettings.keyBindSneak.isKeyDown() || player.isElytraFlying() || player.isRiding()) {
            return false;
        }
        if (player.isPotionActive(MobEffects.BLINDNESS)) {
            return false;
        }
        boolean onLadder = player.isOnLadder();
        if (!keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!keepSprintInWater && player.isInWater()) {
            return false;
        }
        boolean ignoreCollision = onLadder ? keepSprintOnLadders : keepSprintOnCollision;
        if (!ignoreCollision && player.collidedHorizontally) {
            return false;
        }
        return true;
    }
}
