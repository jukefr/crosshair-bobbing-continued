package fr.juke.crosshairbobbing;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entrypoint for the 26.x rows: loads the config, registers the toggle keybind
 * and hands every click to {@link Toggle}.
 *
 * <p>The 1.21.x rows use {@code KeyBindingHelper} instead of {@code KeyMappingHelper} and, on
 * 1.21.1, a string key category; those two variants live in
 * {@code fabric/src/entrypoint/1_21_11} and {@code fabric/src/entrypoint/1_21_1}.</p>
 */
public final class CrosshairBobbingContinued implements ClientModInitializer {
    public static final String MOD_ID = "crosshair-bobbing-continued";
    public static final Logger LOGGER = LoggerFactory.getLogger("Crosshair Bobbing Continued");

    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        Config.load(LOGGER);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.crosshair-bobbing-continued.toggle",
                InputConstants.KEY_B,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> Toggle.handle(client, toggleKey, LOGGER));

        LOGGER.info("Crosshair Bobbing Continued loaded (enabled={})", Config.get().enabled);
    }
}
