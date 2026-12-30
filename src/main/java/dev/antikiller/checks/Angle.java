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

public final class Angle extends Check {
    public Angle(AntiKiller plugin) { super(plugin, "angle"); }

    @Override public void attack(Player p, PlayerData d, Player victim) {
        Location eye = p.getEyeLocation();
        BoundingBox b = victim.getBoundingBox();
        if (Util.distance(eye, b) < 1) return;
        double angle = Util.angle(eye, b.getCenter());
        if (angle > num("degrees", 60)) flag(p, String.format("angle %.0f", angle));
    }
}
