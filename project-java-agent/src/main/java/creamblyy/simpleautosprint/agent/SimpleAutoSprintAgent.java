// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.agent;

import java.io.File;
import java.lang.instrument.Instrumentation;

public final class SimpleAutoSprintAgent {
    private SimpleAutoSprintAgent() {
    }

    public static void premain(String agentArgs, Instrumentation inst) {
        File configDir = (agentArgs != null && !agentArgs.trim().isEmpty())
            ? new File(agentArgs.trim())
            : new File("config");
        SimpleAutoSprintConfig.load(configDir);
        inst.addTransformer(new SimpleAutoSprintTransformer(), false);
        System.out.println("[SimpleAutoSprint] Java Agent 1.1.1 (MC 1.12.2) attached.");
    }
}
