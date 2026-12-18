package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;

/**
 * Criti: вместе с Zeroox бьёт только критами и только в прыжке.
 * Условия крита как в игре: падение после прыжка, не на земле, не в воде, не на лестнице,
 * без слепоты, не в транспорте и без спринта.
 * Пока Criti и Zeroox включены, спринт сбрасывается в воздухе (ToggleSprint вернёт его после приземления),
 * иначе сервер засчитает удар как обычный.
 */
public final class Criti {
    public static boolean canCrit(ClientPlayerEntity p) {
        return !p.isOnGround()
                && p.fallDistance > 0.0
                && p.getVelocity().y < 0
                && !p.isClimbing()
                && !p.isTouchingWater()
                && !p.hasVehicle()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.isSprinting();
    }

    public static void tick(MinecraftClient mc) {
        if (!Module.CRITI.enabled || !Module.ZEROOX.enabled || mc.player == null) return;
        ClientPlayerEntity p = mc.player;
        if (p.isOnGround()) return;
        mc.options.sprintKey.setPressed(false);
        p.setSprinting(false);
    }
}
