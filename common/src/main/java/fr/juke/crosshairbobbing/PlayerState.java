package fr.juke.crosshairbobbing;

import fr.juke.crosshairbobbing.mixin.LivingEntityAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

/**
 * The local player's animation state, in the terms {@link CrosshairAnimation} needs.
 *
 * <p>Everything that uses an API that changed between Minecraft releases is behind
 * {@link Compat}, which each row picks from {@code common/src/compat/<era>}. This class keeps
 * the parts that are identical on every supported release, so the maths stays stable and the
 * animation still looks the same on 1.21.1 and 26.3.</p>
 */
final class PlayerState {
    private PlayerState() {
    }

    static float bob(LocalPlayer player, float partialTicks) {
        return Compat.bob(player, partialTicks);
    }

    static float backwardsWalkDistance(LocalPlayer player, float partialTicks) {
        return Compat.backwardsWalkDistance(player, partialTicks);
    }

    static float swingProgress(LocalPlayer player, float partialTicks) {
        return Compat.swingProgress(player, partialTicks);
    }

    static ItemStack selectedItem(LocalPlayer player) {
        return Compat.selectedItem(player);
    }

    static int selectedSlot(LocalPlayer player) {
        return Compat.selectedSlot(player);
    }

    static UseKind useKind(LocalPlayer player) {
        return Compat.useKind(player);
    }

    static float usingItemProgress(LocalPlayer player, float partialTicks) {
        return Compat.usingItemProgress(player, partialTicks);
    }

    static float fov(Minecraft minecraft, float partialTicks) {
        return Compat.fov(minecraft, partialTicks);
    }

    static float spinProgress(LocalPlayer player, float partialTicks) {
        if (!player.isAutoSpinAttack()) {
            return 0.0f;
        }
        int ticks = ((LivingEntityAccessor) player).crosshairBobbing$autoSpinAttackTicks();
        return Math.max(0.0f, Math.min(1.0f, (20 - ticks + partialTicks) / 20.0f));
    }

    static boolean crouching(LocalPlayer player) {
        return player.getPose() == Pose.CROUCHING || player.isCrouching();
    }

    enum UseKind {
        NONE,
        EATING,
        BOW,
        SPEAR,
        CROSSBOW
    }
}
