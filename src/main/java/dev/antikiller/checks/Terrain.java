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

public final class Terrain extends Check {
    public Terrain(AntiKiller plugin) { super(plugin, "terrain"); }

    @Override public void move(Player p, PlayerData d, Move m) {
        if (!m.hasPos() || !d.hasLast) return;
        Location l = new Location(p.getWorld(), m.x(), m.y(), m.z());
        if (!Util.loaded(l) || Util.exemptMovement(p, d) || d.kbPending
            || p.hasPotionEffect(PotionEffectType.DOLPHINS_GRACE)
            || p.hasPotionEffect(PotionEffectType.WEAVING)) { d.terrainTicks = 0; return; }
        Block feet = l.getBlock();
        boolean web = feet.getType() == Material.COBWEB;
        boolean climb = Tag.CLIMBABLE.isTagged(feet.getType());
        boolean water = feet.getType() == Material.WATER
            && l.clone().add(0, 1, 0).getBlock().getType() == Material.WATER;
        if (!web && !climb && !water) { d.terrainTicks = 0; return; }
        if (++d.terrainTicks <= 10) return; // гасим инерцию после входа
        double h = Math.hypot(m.x() - d.x, m.z() - d.z), dy = m.y() - d.y;
        boolean bad = web ? h > 0.15 || dy > 0.1
            : climb ? h > 0.3 || dy > 0.21
            : h > num("max-water", 0.45) || dy > 0.5;
        d.terrainBuffer = Physics.buffer(d.terrainBuffer, bad ? 0.1 : 0, 0.02);
        if (d.terrainBuffer > 0.5) {
            flag(p, String.format("%s h=%.2f dy=%.2f", web ? "web" : climb ? "climb" : "water", h, dy));
            d.terrainBuffer = 0;
        }
    }
}
