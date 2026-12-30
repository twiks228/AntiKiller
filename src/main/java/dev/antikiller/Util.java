package dev.antikiller;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

public final class Util {
    private Util() {}

    /** Состояния, при которых проверки движения неприменимы. */
    public static boolean exemptMovement(Player p, PlayerData d) {
        return d.inGrace() || p.isInsideVehicle() || p.isGliding() || p.isRiptiding()
            || p.isFlying() || p.getAllowFlight() || p.isSwimming() || p.isSleeping()
            || p.hasPotionEffect(PotionEffectType.LEVITATION);
    }

    public static boolean loaded(Location l) {
        return l.getWorld().isChunkLoaded(l.getBlockX() >> 4, l.getBlockZ() >> 4);
    }

    /** Жидкость, паутина, лестница, лиана, мёд и подобное рядом. */
    public static boolean inSpecialBlock(Location l) {
        for (double dy : new double[]{-0.2, 0, 1, 1.8}) {
            for (double dx : new double[]{-0.31, 0.31}) {
                for (double dz : new double[]{-0.31, 0.31}) {
                    Block b = l.clone().add(dx, dy, dz).getBlock();
                    Material t = b.getType();
                    if (b.isLiquid() || Tag.CLIMBABLE.isTagged(t) || t == Material.COBWEB
                        || t == Material.POWDER_SNOW || t == Material.HONEY_BLOCK
                        || t == Material.BUBBLE_COLUMN || t == Material.SLIME_BLOCK
                        || b.getBlockData() instanceof org.bukkit.block.data.Waterlogged w && w.isWaterlogged())
                        return true;
                }
            }
        }
        return false;
    }

    /** Есть ли опора под ногами: блок, лодка или шалкер. */
    public static boolean nearGround(Player p, Location l) {
        for (double dx : new double[]{-0.31, 0, 0.31})
            for (double dz : new double[]{-0.31, 0, 0.31})
                for (double dy : new double[]{-0.05, -0.55, -1.05}) {
                    Block b = l.clone().add(dx, dy, dz).getBlock();
                    // -1.05 нужен только для заборов и стен высотой 1.5
                    if (dy < -1 && !Tag.FENCES.isTagged(b.getType()) && !Tag.WALLS.isTagged(b.getType())
                        && !Tag.FENCE_GATES.isTagged(b.getType())) continue;
                    if (!b.isPassable()) return true;
                }
        for (Entity e : p.getNearbyEntities(3, 5, 3))
            if (e instanceof Boat || e instanceof Shulker || e.getType().name().equals("HAPPY_GHAST")) return true;
        return false;
    }

    /** Строгая проверка опоры прямо под ногами. */
    public static boolean onGround(Player p, Location l) {
        for (double dx : new double[]{-0.3, 0, 0.3})
            for (double dz : new double[]{-0.3, 0, 0.3}) {
                if (!l.clone().add(dx, -0.05, dz).getBlock().isPassable()) return true;
                Material low = l.clone().add(dx, -0.55, dz).getBlock().getType();
                if (Tag.FENCES.isTagged(low) || Tag.WALLS.isTagged(low) || Tag.FENCE_GATES.isTagged(low)) return true;
            }
        for (Entity e : p.getNearbyEntities(2.5, 4.5, 2.5))
            if (e instanceof Boat || e instanceof Shulker || e.getType().name().equals("HAPPY_GHAST")) return true;
        return false;
    }

    /** Скользкость блока под ногами (ванильные значения). */
    public static double slip(Location l) {
        Material t = l.clone().add(0, -0.5, 0).getBlock().getType();
        if (t == Material.BLUE_ICE) return 0.989;
        if (Tag.ICE.isTagged(t)) return 0.98;
        return t == Material.SLIME_BLOCK ? 0.8 : 0.6;
    }

    /** Обновляет и проверяет «особое окружение», где формулы физики неприменимы. */
    public static boolean special(Player p, PlayerData d, Location l, long time) {
        if (p.isInWater() || inSpecialBlock(l) || Tag.BEDS.isTagged(l.clone().add(0, -0.3, 0).getBlock().getType()))
            d.specialUntil = time + 1500;
        return time < d.specialUntil;
    }

    public static double distance(Location eye, BoundingBox b) {
        double x = gap(eye.getX(), b.getMinX(), b.getMaxX());
        double y = gap(eye.getY(), b.getMinY(), b.getMaxY());
        double z = gap(eye.getZ(), b.getMinZ(), b.getMaxZ());
        return Math.sqrt(x * x + y * y + z * z);
    }
    private static double gap(double v, double min, double max) { return Math.max(0, Math.max(min - v, v - max)); }

    public static double angle(Location eye, Vector point) {
        Vector to = point.clone().subtract(eye.toVector());
        if (to.lengthSquared() < 1.0E-4) return 0;
        return Math.toDegrees(eye.getDirection().angle(to));
    }
}
