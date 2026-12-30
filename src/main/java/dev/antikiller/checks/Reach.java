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

public final class Reach extends Check {
    public Reach(AntiKiller plugin) { super(plugin, "reach"); }

    @Override public void attack(Player p, PlayerData d, Player victim) {
        var attr = p.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);
        if (attr == null) return;
        // компенсация лагов: где была жертва на экране атакующего
        long seen = System.currentTimeMillis() - Math.min(p.getPing(), 1000) - 100;
        double best = Util.distance(p.getEyeLocation(), victim.getBoundingBox());
        double half = victim.getWidth() / 2;
        for (var s : plugin.data(victim).history) {
            if (Math.abs(s.time() - seen) > 150 || s.loc().getWorld() != p.getWorld()) continue;
            Location l = s.loc();
            BoundingBox box = new BoundingBox(l.getX() - half, l.getY(), l.getZ() - half,
                l.getX() + half, l.getY() + victim.getHeight(), l.getZ() + half);
            best = Math.min(best, Util.distance(p.getEyeLocation(), box));
        }
        double limit = attr.getValue() + num("margin", 0.4);
        if (best > limit) flag(p, String.format("%.2f > %.2f", best, limit));
    }
}
