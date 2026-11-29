package fr.juke.crosshairbobbing;

import fr.juke.crosshairbobbing.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

/**
 * Minecraft 1.21.1 API shim. This is the only file in the mod that knows the 1.21.1 shape of
 * the item-use enum, the pre-avatar-state bob fields, the selected-slot field and the
 * {@code GameRenderer#getFov} invoker, which returns a {@code double} here.
 */
final class Compat {
    private Compat() {
    }

    static float bob(LocalPlayer player, float partialTicks) {
        return Mth.lerp(partialTicks, player.oBob, player.bob);
    }

    static float backwardsWalkDistance(LocalPlayer player, float partialTicks) {
        return -(player.walkDist + (player.walkDist - player.walkDistO) * partialTicks);
    }

    static float swingProgress(LocalPlayer player, float partialTicks) {
        return player.getAttackAnim(partialTicks);
    }

    static ItemStack selectedItem(LocalPlayer player) {
        return player.getInventory().getSelected();
    }

    static int selectedSlot(LocalPlayer player) {
        return player.getInventory().selected;
    }

    static PlayerState.UseKind useKind(LocalPlayer player) {
        if (!player.isUsingItem()) {
            return PlayerState.UseKind.NONE;
        }
        ItemStack stack = player.getUseItem();
        UseAnim animation = stack.getUseAnimation();
        if (animation == UseAnim.EAT || animation == UseAnim.DRINK) {
            return PlayerState.UseKind.EATING;
        }
        if (animation == UseAnim.BOW) {
            return PlayerState.UseKind.BOW;
        }
        if (animation == UseAnim.SPEAR) {
            return PlayerState.UseKind.SPEAR;
        }
        if (stack.getItem() instanceof CrossbowItem && !CrossbowItem.isCharged(stack)) {
            return PlayerState.UseKind.CROSSBOW;
        }
        return PlayerState.UseKind.NONE;
    }

    static float usingItemProgress(LocalPlayer player, float partialTicks) {
        if (!player.isUsingItem()) {
            return 1.0f;
        }
        ItemStack stack = player.getUseItem();
        float used = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTicks + 1.0f);
        if (stack.getUseAnimation() == UseAnim.BOW) {
            return Math.min(used / 20.0f, 1.0f);
        }
        if (stack.getUseAnimation() == UseAnim.SPEAR) {
            return Math.min(used / 10.0f, 1.0f);
        }
        int duration = Math.max(1, stack.getUseDuration(player));
        return used / duration;
    }

    static float fov(Minecraft minecraft, float partialTicks) {
        return (float) ((GameRendererAccessor) minecraft.gameRenderer)
                .crosshairBobbing$getFov(minecraft.gameRenderer.getMainCamera(), partialTicks, true);
    }

    static void showOverlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
