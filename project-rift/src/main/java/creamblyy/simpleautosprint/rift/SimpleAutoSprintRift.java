// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.rift;

import org.dimdev.rift.listener.client.ClientTickable;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class SimpleAutoSprintRift implements ClientTickable {
    private boolean initialized = false;
    private boolean failed = false;

    private Method mGetMinecraft;
    private Field fPlayer;
    private Field fCurrentScreen;
    private Field fMovementInput;
    private Field fMoveForward;
    private Field fCapabilities;
    private Field fAllowFlying;
    private Field fCollidedHorizontally;
    private Object blindnessPotion;

    private Method mGetFoodStats;
    private Method mGetFoodLevel;
    private Method mIsHandActive;
    private Method mIsSneaking;
    private Method mIsRiding;
    private Method mIsPotionActive;
    private Method mIsOnLadder;
    private Method mIsInWater;
    private Method mSetSprinting;

    public SimpleAutoSprintRift() {
        SimpleAutoSprintConfig.load(new File("config"));
    }

    @Override
    public void clientTick() {
        if (!SimpleAutoSprintConfig.isAutoSprintEnabled) {
            return;
        }
        if (!ensureInit()) {
            return;
        }
        try {
            Object mc = mGetMinecraft.invoke(null);
            if (mc == null || fCurrentScreen.get(mc) != null) {
                return;
            }
            Object player = fPlayer.get(mc);
            if (player == null) {
                return;
            }
            if (canSprint(player)) {
                mSetSprinting.invoke(player, Boolean.TRUE);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean canSprint(Object player) throws Throwable {
        Object input = fMovementInput.get(player);
        if (input == null || fMoveForward.getFloat(input) <= 0.0F) {
            return false;
        }
        Object foodStats = mGetFoodStats.invoke(player);
        Object caps = fCapabilities.get(player);
        int foodLevel = ((Integer) mGetFoodLevel.invoke(foodStats)).intValue();
        boolean allowFlying = fAllowFlying.getBoolean(caps);
        if (foodLevel <= 6 && !allowFlying) {
            return false;
        }
        if (((Boolean) mIsHandActive.invoke(player)).booleanValue()
                || ((Boolean) mIsSneaking.invoke(player)).booleanValue()
                || ((Boolean) mIsRiding.invoke(player)).booleanValue()) {
            return false;
        }
        if (blindnessPotion != null && ((Boolean) mIsPotionActive.invoke(player, blindnessPotion)).booleanValue()) {
            return false;
        }
        boolean onLadder = ((Boolean) mIsOnLadder.invoke(player)).booleanValue();
        if (!SimpleAutoSprintConfig.keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!SimpleAutoSprintConfig.keepSprintInWater && ((Boolean) mIsInWater.invoke(player)).booleanValue()) {
            return false;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintConfig.keepSprintOnLadders
            : SimpleAutoSprintConfig.keepSprintOnCollision;
        if (!ignoreCollision && fCollidedHorizontally.getBoolean(player)) {
            return false;
        }
        return true;
    }

    public boolean ensureInit() {
        if (initialized) {
            return !failed;
        }
        try {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            if (cl == null) {
                cl = SimpleAutoSprintRift.class.getClassLoader();
            }
            boolean obf;
            Class<?> cMc;
            try {
                cMc = Class.forName("cft", false, cl);
                obf = true;
            } catch (ClassNotFoundException e) {
                cMc = Class.forName("net.minecraft.client.Minecraft", false, cl);
                obf = false;
            }

            Class<?> cPlayerSP = Class.forName(obf ? "ctj" : "net.minecraft.client.entity.EntityPlayerSP", false, cl);
            Class<?> cMovementInput = Class.forName(obf ? "cth" : "net.minecraft.util.MovementInput", false, cl);
            Class<?> cFoodStats = Class.forName(obf ? "apt" : "net.minecraft.util.FoodStats", false, cl);
            Class<?> cCaps = Class.forName(obf ? "aoe" : "net.minecraft.entity.player.PlayerCapabilities", false, cl);
            Class<?> cPotion = Class.forName(obf ? "aej" : "net.minecraft.potion.Potion", false, cl);
            Class<?> cMobEffects = Class.forName(obf ? "aem" : "net.minecraft.init.MobEffects", false, cl);

            mGetMinecraft = findMethod(cMc, new Class<?>[0], obf ? "s" : "func_71410_x", "getInstance");
            fPlayer = findField(cMc, obf ? "i" : "field_71439_g", "player");
            fCurrentScreen = findField(cMc, obf ? "m" : "field_71462_r", "currentScreen");
            fMovementInput = findField(cPlayerSP, obf ? "e" : "field_71158_b", "movementInput");
            fMoveForward = findField(cMovementInput, obf ? "b" : "field_192832_b", "moveForward");
            fCapabilities = findField(cPlayerSP, obf ? "bV" : "field_71075_bZ", "abilities");
            fAllowFlying = findField(cCaps, obf ? "c" : "field_75101_c", "allowFlying");
            fCollidedHorizontally = findField(cPlayerSP, obf ? "B" : "field_70123_F", "collidedHorizontally");

            Field fBlindness = findField(cMobEffects, obf ? "o" : "field_76440_q", "BLINDNESS");
            blindnessPotion = fBlindness.get(null);

            mGetFoodStats = findMethod(cPlayerSP, new Class<?>[0], obf ? "dw" : "func_71024_bL", "getFoodStats");
            mGetFoodLevel = findMethod(cFoodStats, new Class<?>[0], obf ? "a" : "func_75116_a", "getFoodLevel");
            mIsHandActive = findMethod(cPlayerSP, new Class<?>[0], obf ? "cT" : "func_184587_cr", "isHandActive");
            mIsSneaking = findMethod(cPlayerSP, new Class<?>[0], obf ? "aZ" : "func_70093_af", "isSneaking");
            mIsRiding = findMethod(cPlayerSP, new Class<?>[0], obf ? "aW" : "func_184218_aH", "isPassenger");
            mIsPotionActive = findMethod(cPlayerSP, new Class<?>[]{cPotion}, obf ? "a" : "func_70644_a", "isPotionActive");
            mIsOnLadder = findMethod(cPlayerSP, new Class<?>[0], obf ? "z_" : "func_70617_f_", "isOnLadder");
            mIsInWater = findMethod(cPlayerSP, new Class<?>[0], obf ? "an" : "func_70090_H", "isInWater");
            mSetSprinting = findMethod(cPlayerSP, new Class<?>[]{boolean.class}, obf ? "f" : "func_70031_b", "setSprinting");
        } catch (Throwable t) {
            failed = true;
        } finally {
            initialized = true;
        }
        return !failed;
    }

    private static Field findField(Class<?> cls, String primary, String fallback) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(primary);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
            try {
                Field f = c.getDeclaredField(fallback);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(cls.getName() + "." + primary + " / " + fallback);
    }

    private static Method findMethod(Class<?> cls, Class<?>[] params, String primary, String fallback) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(primary, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
            try {
                Method m = c.getDeclaredMethod(fallback, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(cls.getName() + "." + primary + " / " + fallback);
    }
}
