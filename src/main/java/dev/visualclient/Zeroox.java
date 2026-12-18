package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
 * Бьёт игрока под прицелом, когда вы в падении после прыжка.
 * С включённым Criti бьёт только настоящими критами и только после прыжка (не при сходе с края):
 * условия крита проверяет Criti.canCrit. Если они не выполнены, удара нет.
 */
public final class Zeroox {
    private static boolean wasGround = true;
    private static boolean jumped;

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        ClientPlayerEntity me = mc.player;

        // Прыжок: оторвались от земли с движением вверх. Сход с блока вниз прыжком не считается.
        boolean ground = me.isOnGround();
        if (ground) jumped = false;
        else if (wasGround && me.getVelocity().y > 0) jumped = true;
        wasGround = ground;

        if (!Module.ZEROOX.enabled || mc.interactionManager == null || mc.currentScreen != null) return;
        if (ground || me.getVelocity().y >= 0 || me.isTouchingWater() || me.isClimbing()) return;
        PlayerEntity target = lookedAt(mc);
        if (target == null) return;

        // Criti: только настоящие криты и только после прыжка. Спринт в воздухе сбрасывает Criti.tick.
        if (Module.CRITI.enabled && (!jumped || !Criti.canCrit(me))) return;

        if (me.getAttackCooldownProgress(0.5f) < 0.95f) return;
        mc.interactionManager.attackEntity(me, target);
        me.swingHand(Hand.MAIN_HAND);
    }

    private static PlayerEntity lookedAt(MinecraftClient mc) {
        if (!(mc.crosshairTarget instanceof EntityHitResult hit) || hit.getType() != HitResult.Type.ENTITY) return null;
        if (!(hit.getEntity() instanceof PlayerEntity target) || !Killer.isTarget(mc.player, target)) return null;
        return target;
    }
}
