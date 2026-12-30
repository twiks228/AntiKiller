package dev.antikiller.checks;

import dev.antikiller.*;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.*;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

public final class Velocity extends Check {
    public Velocity(AntiKiller plugin) { super(plugin, "velocity"); }

    // лучший тик внутри окна должен дать хотя бы часть отбрасывания
    @Override public void move(Player p, PlayerData d, Move m) {
        if (!d.kbPending || d.kbSkip || !d.hasLast) return;
        double h = Math.hypot(d.kbX, d.kbZ);
        if (m.hasPos()) {
            Location l = new Location(p.getWorld(), m.x(), m.y(), m.z());
            if (p.isInsideVehicle() || p.isGliding() || p.isFlying() || !Util.loaded(l) || Util.inSpecialBlock(l)
                || !l.clone().add(0, 2.3, 0).getBlock().isPassable()
                || h > 0.01 && !l.clone().add(d.kbX / h * 0.6, 0.5, d.kbZ / h * 0.6).getBlock().isPassable()) {
                d.kbSkip = true;
                return;
            }
            d.kbRise = Math.max(d.kbRise, m.y() - d.y);
            if (h > 0.25) d.kbBest = Math.max(d.kbBest, ((m.x() - d.x) * d.kbX + (m.z() - d.z) * d.kbZ) / (h * h));
        }
        if (!d.kbConfirmed || d.kbLeft > 1) return;
        double min = num("min-ratio", 0.5);
        if (d.kbY > 0.2 && d.kbRise < d.kbY * min) flag(p, String.format("vertical %.2f of %.2f", d.kbRise, d.kbY));
        if (h > 0.25 && d.kbBest < min) flag(p, String.format("horizontal %.0f%%", d.kbBest * 100));
    }
}
