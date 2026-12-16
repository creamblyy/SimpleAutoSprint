// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

import net.minecraft.client.Minecraft;

import java.io.File;

public class mod_SimpleAutoSprint extends BaseMod {
    private boolean configLoaded = false;

    @Override
    public String getVersion() {
        return "1.1.1 (MC 1.5.2)";
    }

    @Override
    public void load() {
        ModLoader.setInGameHook(this, true, true);
    }

    @Override
    public boolean onTickInGame(float partialTicks, Minecraft minecraft) {
        if (minecraft == null) {
            return true;
        }
        if (!configLoaded) {
            configLoaded = true;
            File baseDir = minecraft.E != null ? minecraft.E : new File(".");
            SimpleAutoSprintModLoaderConfig.load(new File(baseDir, "config"));
        }
        if (!SimpleAutoSprintModLoaderConfig.isAutoSprintEnabled) {
            return true;
        }
        bdv player = minecraft.g;
        if (player == null || minecraft.s != null) {
            return true;
        }
        if (canSprint(player)) {
            player.c(true);
        }
        return true;
    }

    private boolean canSprint(bdv player) {
        if (player.b == null || player.b.b <= 0.0F) {
            return false;
        }
        if (player.cn().a() <= 6 && !player.ce.c) {
            return false;
        }
        if (player.bX() || player.ag() || player.o != null) {
            return false;
        }
        if (player.a(mk.q)) {
            return false;
        }
        boolean onLadder = player.g_();
        if (!SimpleAutoSprintModLoaderConfig.keepSprintOnLadders && onLadder) {
            return false;
        }
        if (!SimpleAutoSprintModLoaderConfig.keepSprintInWater && player.G()) {
            return false;
        }
        boolean ignoreCollision = onLadder
            ? SimpleAutoSprintModLoaderConfig.keepSprintOnLadders
            : SimpleAutoSprintModLoaderConfig.keepSprintOnCollision;
        if (!ignoreCollision && player.G) {
            return false;
        }
        return true;
    }
}
