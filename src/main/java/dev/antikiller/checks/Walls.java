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

public final class Walls extends Check {
    public Walls(AntiKiller plugin) { super(plugin, "walls"); }

    @Override public void attack(Player p, PlayerData d, Player victim) {
        Location eye = p.getEyeLocation();
        for (double h : new double[]{0.1, victim.getHeight() / 2, victim.getHeight() - 0.1}) {
            Vector to = victim.getLocation().add(0, h, 0).toVector().subtract(eye.toVector());
            double len = to.length();
            if (len < 0.5 || p.getWorld().rayTraceBlocks(eye, to.normalize(), len, FluidCollisionMode.NEVER, true) == null)
                return;
        }
        flag(p, "hit through block");
    }
}
