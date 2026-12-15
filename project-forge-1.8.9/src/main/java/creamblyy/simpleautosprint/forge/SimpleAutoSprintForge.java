// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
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
        if (MODID.equals(event.modID)) {
            syncConfig();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isAutoSprintEnabled) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x(); // getMinecraft()
        EntityPlayerSP player = mc.field_71439_g; // thePlayer
        if (player == null || mc.field_71462_r != null) { // currentScreen
            return;
        }
        if (canSprint(mc, player)) {
            player.func_70031_b(true); // setSprinting(true)
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isAutoSprintEnabled || !keepSprintAfterAttack) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x(); // getMinecraft()
        EntityPlayerSP player = mc.field_71439_g; // thePlayer
        if (player != null && event.entityPlayer == player && canSprint(mc, player)) {
            player.func_70031_b(true); // setSprinting(true)
        }
    }

    private boolean canSprint(Minecraft mc, EntityPlayerSP player) {
        if (player.field_71158_b == null || player.field_71158_b.field_78900_b <= 0.0F) { // movementInput.moveForward
            return false;
        }
        if ((float) player.func_71024_bL().func_75116_a() <= 6.0F && !player.field_71075_bZ.field_75101_c) { // getFoodStats().getFoodLevel(), capabilities.allowFlying
            return false;
        }
        if (player.func_71039_bw() || mc.field_71474_y.field_74311_E.func_151470_d() || player.func_70115_ae()) { // isUsingItem(), gameSettings.keyBindSneak.isKeyDown(), isRiding()
            return false;
        }
        if (player.func_70644_a(Potion.field_76440_q)) { // isPotionActive(Potion.blindness)
            return false;
        }
        boolean onLadder = player.func_70617_f_(); // isOnLadder()
        if (!keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!keepSprintInWater && player.func_70090_H()) { // isInWater()
            return false;
        }
        boolean ignoreCollision = onLadder ? keepSprintOnLadders : keepSprintOnCollision;
        if (!ignoreCollision && player.field_70123_F) { // isCollidedHorizontally
            return false;
        }
        return true;
    }
}
