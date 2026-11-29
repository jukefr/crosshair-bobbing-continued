package fr.juke.crosshairbobbing;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NeoForge client entrypoint for the 1.21.11 and 26.x rows: loads the config, registers the
 * key category and the toggle keybind, and hands every click to {@link Toggle}.
 *
 * <p>The 1.21.1 row has no {@code KeyMapping.Category} and no
 * {@code RegisterKeyMappingsEvent#registerCategory}; its entrypoint lives in
 * {@code neoforge/src/entrypoint/1_21_1/java}.</p>
 */
@Mod(value = CrosshairBobbingContinued.MOD_ID, dist = Dist.CLIENT)
public final class CrosshairBobbingContinued {
    /** NeoForge mod ids cannot contain hyphens. The config file keeps the hyphenated name. */
    public static final String MOD_ID = "crosshair_bobbing_continued";
    public static final Logger LOGGER = LoggerFactory.getLogger("Crosshair Bobbing Continued");

    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
    private static KeyMapping toggleKey;

    public CrosshairBobbingContinued(IEventBus modEventBus) {
        Config.load(LOGGER);

        modEventBus.addListener(this::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);

        LOGGER.info("Crosshair Bobbing Continued loaded (enabled={})", Config.get().enabled);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        toggleKey = new KeyMapping(
                "key.crosshair-bobbing-continued.toggle",
                InputConstants.KEY_B,
                CATEGORY);
        event.register(toggleKey);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Toggle.handle(Minecraft.getInstance(), toggleKey, LOGGER);
    }
}
