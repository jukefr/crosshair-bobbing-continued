package fr.juke.crosshairbobbing;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

/**
 * The B key: flip {@code enabled}, save the config and say so in the action bar.
 *
 * <p>Shared by both loaders and every row. The key mapping itself is built by the loader
 * entrypoint, because the keybind API and the key category changed in 1.21.11; sending the
 * action bar message is era-specific, so it goes through {@link Compat}.</p>
 */
final class Toggle {
    private Toggle() {
    }

    static void handle(Minecraft minecraft, KeyMapping key, Logger logger) {
        if (key == null) {
            return;
        }
        while (key.consumeClick()) {
            toggle(minecraft, logger);
        }
    }

    private static void toggle(Minecraft minecraft, Logger logger) {
        Config config = Config.get();
        config.enabled = !config.enabled;
        Config.save(logger);
        if (minecraft.player == null) {
            return;
        }
        Component state = Component.translatable(config.enabled
                        ? "crosshair-bobbing-continued.state.on"
                        : "crosshair-bobbing-continued.state.off")
                .withStyle(config.enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
        Compat.showOverlay(minecraft.player,
                Component.translatable("crosshair-bobbing-continued.toggle", state));
    }
}
