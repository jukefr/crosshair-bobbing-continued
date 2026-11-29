package fr.juke.crosshairbobbing.util;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

/**
 * Where the config file lives on Fabric. The NeoForge copy of this class is the only other
 * file that differs between the two loaders.
 */
public final class Paths {
    private Paths() {
    }

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
