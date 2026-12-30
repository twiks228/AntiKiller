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

public final class AutoClicker extends Check {
    public AutoClicker(AntiKiller plugin) { super(plugin, "autoclicker"); }

    @Override public void swing(Player p, PlayerData d, long time) {
        long gap = time - d.lastSwing;
        d.lastSwing = time;
        if (d.digging || time - d.lastDrop < 100 || gap > 500) return;
        d.clicks.add(gap);
        if (d.clicks.size() < 30) return;
        double mean = d.clicks.stream().mapToLong(Long::longValue).average().orElse(500);
        double dev = Math.sqrt(d.clicks.stream().mapToDouble(x -> (x - mean) * (x - mean)).average().orElse(0));
        d.clicks.clear();
        double cps = 1000 / Math.max(1, mean);
        if (cps > num("max-cps", 20) || cps > 8 && dev < num("min-deviation-ms", 8))
            flag(p, String.format("cps %.1f dev %.1f", cps, dev));
    }
}
