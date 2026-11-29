package fr.juke.crosshairbobbing;

import fr.juke.crosshairbobbing.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;

/**
 * Minecraft 1.21.11 API shim. 1.21.11 already has the avatar-state bob, the
 * {@code ItemUseAnimation} enum and the modern selected-item/slot getters, but the FOV still
 * comes from the {@code GameRenderer#getFov} invoker, which returns a {@code float} here.
 */
final class Compat {
    private Compat() {
    }

    static float bob(LocalPlayer player, float partialTicks) {
        return player.avatarState().getInterpolatedBob(partialTicks);
    }

    static float backwardsWalkDistance(LocalPlayer player, float partialTicks) {
        return player.avatarState().getBackwardsInterpolatedWalkDistance(partialTicks);
    }

    static float swingProgress(LocalPlayer player, float partialTicks) {
        return player.getAttackAnim(partialTicks);
    }

    static ItemStack selectedItem(LocalPlayer player) {
        return player.getInventory().getSelectedItem();
    }

    static int selectedSlot(LocalPlayer player) {
        return player.getInventory().getSelectedSlot();
    }

    static PlayerState.UseKind useKind(LocalPlayer player) {
        if (!player.isUsingItem()) {
            return PlayerState.UseKind.NONE;
        }
        ItemStack stack = player.getUseItem();
        ItemUseAnimation animation = stack.getUseAnimation();
        if (animation == ItemUseAnimation.EAT || animation == ItemUseAnimation.DRINK) {
            return PlayerState.UseKind.EATING;
        }
        if (animation == ItemUseAnimation.BOW) {
            return PlayerState.UseKind.BOW;
        }
        if (animation == ItemUseAnimation.SPEAR || animation == ItemUseAnimation.TRIDENT) {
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
        if (stack.getUseAnimation() == ItemUseAnimation.BOW) {
            return Math.min(used / 20.0f, 1.0f);
        }
        if (stack.getUseAnimation() == ItemUseAnimation.SPEAR
                || stack.getUseAnimation() == ItemUseAnimation.TRIDENT) {
            return Math.min(used / 10.0f, 1.0f);
        }
        int duration = Math.max(1, stack.getUseDuration(player));
        return used / duration;
    }

    static float fov(Minecraft minecraft, float partialTicks) {
        return ((GameRendererAccessor) minecraft.gameRenderer)
                .crosshairBobbing$getFov(minecraft.gameRenderer.getMainCamera(), partialTicks, true);
    }

    static void showOverlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
