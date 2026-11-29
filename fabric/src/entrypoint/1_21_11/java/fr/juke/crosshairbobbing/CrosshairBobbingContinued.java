package fr.juke.crosshairbobbing;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entrypoint for the {@code fabric-1_21_11} row. 1.21.11 already has
 * {@code KeyMapping.Category} but still registers keys with {@code KeyBindingHelper};
 * {@code KeyMappingHelper} arrives in 26.x.
 *
 * <p>This file is the row overlay for {@code fabric/src/main/java}, which carries the 26.x
 * entrypoint. Same class name, same loader, different keybind helper: a row needs exactly one
 * of them, which is why this one lives under {@code fabric/src/targets/}.</p>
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
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.crosshair-bobbing-continued.toggle",
                InputConstants.KEY_B,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> Toggle.handle(client, toggleKey, LOGGER));

        LOGGER.info("Crosshair Bobbing Continued loaded (enabled={})", Config.get().enabled);
    }
}
