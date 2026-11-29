package fr.juke.crosshairbobbing;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entrypoint for the {@code fabric-1_21_1} row. 1.21.1 has no
 * {@code KeyMapping.Category}, no {@code KeyMappingHelper} and no
 * {@code sendOverlayMessage}; the key category is a translation key.
 *
 * <p>One of three Fabric entrypoint variants, named per row by the {@code entrypoint} field in
 * {@code gradle/targets.properties}. Same class name, same loader, different keybind API, so each
 * variant has its own directory and no row ever compiles two copies.</p>
 */
public final class CrosshairBobbingContinued implements ClientModInitializer {
    public static final String MOD_ID = "crosshair-bobbing-continued";
    public static final Logger LOGGER = LoggerFactory.getLogger("Crosshair Bobbing Continued");

    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        Config.load(LOGGER);

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.crosshair-bobbing-continued.toggle",
                InputConstants.KEY_B,
                "key.categories.crosshair-bobbing-continued"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> Toggle.handle(client, toggleKey, LOGGER));

        LOGGER.info("Crosshair Bobbing Continued loaded (enabled={})", Config.get().enabled);
    }
}
