package fr.juke.crosshairbobbing.util;

import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

/**
 * Where the config file lives on NeoForge. The Fabric copy of this class is the only other
 * file that differs between the two loaders.
 */
public final class Paths {
    private Paths() {
    }

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }
}
