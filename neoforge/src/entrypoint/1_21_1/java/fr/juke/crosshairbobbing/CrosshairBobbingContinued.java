package fr.juke.crosshairbobbing;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NeoForge client entrypoint for the {@code neoforge-1_21_1} row. 1.21.1 has no
 * {@code KeyMapping.Category}, so the key uses a translation-key category and
 * {@code RegisterKeyMappingsEvent} has no {@code registerCategory}.
 *
 * <p>One of two NeoForge entrypoint variants, named per row by the {@code entrypoint} field in
 * {@code gradle/targets.properties}. Same class name, same loader, different keybind API, so each
 * variant has its own directory and no row ever compiles two copies.</p>
 */
@Mod(value = CrosshairBobbingContinued.MOD_ID, dist = Dist.CLIENT)
public final class CrosshairBobbingContinued {
    /** NeoForge mod ids cannot contain hyphens. The config file keeps the hyphenated name. */
    public static final String MOD_ID = "crosshair_bobbing_continued";
    public static final Logger LOGGER = LoggerFactory.getLogger("Crosshair Bobbing Continued");

    private static KeyMapping toggleKey;

    public CrosshairBobbingContinued(IEventBus modEventBus) {
        Config.load(LOGGER);

        modEventBus.addListener(this::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);

        LOGGER.info("Crosshair Bobbing Continued loaded (enabled={})", Config.get().enabled);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.crosshair-bobbing-continued.toggle",
                InputConstants.KEY_B,
                "key.categories.crosshair-bobbing-continued");
        event.register(toggleKey);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Toggle.handle(Minecraft.getInstance(), toggleKey, LOGGER);
    }
}
