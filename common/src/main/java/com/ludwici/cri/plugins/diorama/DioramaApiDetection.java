package com.ludwici.cri.plugins.diorama;

import org.spongepowered.asm.service.MixinService;

import java.io.IOException;

public final class DioramaApiDetection {
    private static Boolean available;

    private DioramaApiDetection() {}

    public static boolean isAvailable() {
        if (available == null) {
            try {
                MixinService.getService().getBytecodeProvider().getClassNode("dev.diorama.api.MapLayer");
                available = true;
            } catch (ClassNotFoundException | IOException | LinkageError e) {
                available = false;
            }
        }
        return available;
    }
}
