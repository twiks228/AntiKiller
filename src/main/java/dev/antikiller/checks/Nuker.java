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

public final class Nuker extends Check {
    public Nuker(AntiKiller plugin) { super(plugin, "nuker"); }

    // мгновенно ломаемые блоки не считаются
    @Override public void breakBlock(Player p, PlayerData d, BlockBreakEvent e) {
        if (e.getBlock().getBreakSpeed(p) >= 1) return;
        int n = PlayerData.perSecond(d.breaks);
        if (n > num("per-second", 10)) { flag(p, n + " blocks/s"); d.breaks.clear(); }
    }
}
