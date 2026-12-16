// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.nil;

import nilloader.api.ClassTransformer;
import nilloader.api.NilLogger;

import java.io.File;

public class SimpleAutoSprintPremain implements Runnable {
    public static final NilLogger LOGGER = NilLogger.get("SimpleAutoSprint");

    @Override
    public void run() {
        SimpleAutoSprintConfig.load(new File("config"));
        ClassTransformer.register(new SimpleAutoSprintTransformer());
        LOGGER.info("SimpleAutoSprint 1.1.1 (NilLoader) initialized.");
    }
}
