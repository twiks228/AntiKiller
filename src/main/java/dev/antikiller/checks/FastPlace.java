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

public final class FastPlace extends Check {
    public FastPlace(AntiKiller plugin) { super(plugin, "fastplace"); }

    @Override public void place(Player p, PlayerData d, BlockPlaceEvent e) {
        int n = PlayerData.perSecond(d.places);
        if (n > num("per-second", 14)) { flag(p, n + " blocks/s"); d.places.clear(); }
    }
}
