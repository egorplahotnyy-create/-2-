package dev.visualclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Мгновенно наводит прицел на ближайшего другого игрока, кроме ников из белого списка. */
public final class Killer {
    public static void tick(MinecraftClient mc) {
        if (!Module.KILLER.enabled || mc.player == null || mc.world == null || mc.currentScreen != null) return;
        ClientPlayerEntity me = mc.player;

        PlayerEntity best = null;
        double bestDist = Config.KILLER_RANGE * Config.KILLER_RANGE;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (!isTarget(me, p)) continue;
            double d = me.squaredDistanceTo(p);
            if (d < bestDist && me.canSee(p)) {
                bestDist = d;
                best = p;
            }
        }
        if (best == null) return;

        Vec3d eye = me.getEyePos();
        Vec3d to = best.getBoundingBox().getCenter();
        double dx = to.x - eye.x, dy = to.y - eye.y, dz = to.z - eye.z;
        float yaw = (float) (MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90f;
        float pitch = (float) -(MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI);
        me.setYaw(yaw);
        me.setPitch(MathHelper.clamp(pitch, -90f, 90f));
    }

    /** Другой живой игрок, не наблюдатель и не из белого списка. */
    public static boolean isTarget(PlayerEntity me, PlayerEntity p) {
        return p != me && p.isAlive() && !p.isSpectator() && !Config.isWhitelisted(p.getName().getString());
    }
}
