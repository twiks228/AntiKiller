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

public final class FastBreak extends Check {
    public FastBreak(AntiKiller plugin) { super(plugin, "fastbreak"); }

    @Override public void breakBlock(Player p, PlayerData d, BlockBreakEvent e) {
        float speed = e.getBlock().getBreakSpeed(p);
        if (speed >= 1 || speed <= 0 || !e.getBlock().getLocation().equals(d.digBlock)) return;
        long need = (long) Math.ceil(1 / speed) * 50, took = System.currentTimeMillis() - d.digStart;
        if (took < need * 0.7 - 150) flag(p, took + " < " + need + " ms");
    }
}
