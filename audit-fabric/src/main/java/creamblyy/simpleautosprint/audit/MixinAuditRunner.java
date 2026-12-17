// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.audit;

import creamblyy.simpleautosprint.config.SimpleAutoSprintConfig;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MixinAuditRunner implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        if (!Boolean.getBoolean("simpleautosprint.mixinAudit")) {
            return;
        }
        try {
            System.out.println("[SimpleAutoSprint] Starting Mixin audit...");
            MixinEnvironment.getCurrentEnvironment().audit();

            // Verify config load/save including HUD position fallback in target runtime
            File dir = Files.createTempDirectory("sas-audit-cfg").toFile();
            File cfg = new File(dir, "simpleautosprint.json");
            Files.write(cfg.toPath(), "{\"showHudIndicator\":true}\n".getBytes(StandardCharsets.UTF_8));
            SimpleAutoSprintConfig.load(cfg);
            if (SimpleAutoSprintConfig.getInstance().getHudPosition() != SimpleAutoSprintConfig.HudPosition.TOP_LEFT) {
                throw new AssertionError("Expected TOP_LEFT default on legacy config");
            }
            SimpleAutoSprintConfig.getInstance().hudPosition = SimpleAutoSprintConfig.HudPosition.TOP_RIGHT;
            SimpleAutoSprintConfig.save();
            SimpleAutoSprintConfig.load(cfg);
            if (SimpleAutoSprintConfig.getInstance().getHudPosition() != SimpleAutoSprintConfig.HudPosition.TOP_RIGHT) {
                throw new AssertionError("Expected TOP_RIGHT after save/reload");
            }

            System.out.println("[SimpleAutoSprint] Mixin audit PASSED.");
            System.out.flush();
            System.exit(0);
        } catch (Throwable t) {
            System.err.println("[SimpleAutoSprint] Mixin audit FAILED:");
            t.printStackTrace(System.err);
            System.err.flush();
            System.exit(1);
        }
    }
}
