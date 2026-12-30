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

public final class Scaffold extends Check {
    public Scaffold(AntiKiller plugin) { super(plugin, "scaffold"); }

    @Override public void place(Player p, PlayerData d, BlockPlaceEvent e) {
        Block b = e.getBlockPlaced(), against = e.getBlockAgainst();
        Location eye = p.getEyeLocation();
        // грань, к которой ставят блок, должна быть видна игроку
        var face = against.getFace(b);
        if (face != null && against.getType().isOccluding()) {
            Vector rel = eye.toVector().subtract(against.getLocation().add(0.5, 0.5, 0.5).toVector());
            double side = rel.getX() * face.getModX() + rel.getY() * face.getModY() + rel.getZ() * face.getModZ();
            if (side < 0.45) flag(p, "invisible face " + face);
        }
        if (b.getY() >= p.getLocation().getY() || p.isSneaking()) { d.scaffoldStreak = 0; return; }
        double angle = Util.angle(eye, against.getLocation().add(0.5, 0.5, 0.5).toVector());
        boolean bad = angle > num("degrees", 75) || d.yawDelta > 60 || p.isSprinting() && d.pitch > 70;
        d.scaffoldStreak = bad ? d.scaffoldStreak + 1 : 0;
        if (d.scaffoldStreak >= 3) { flag(p, String.format("angle %.0f yaw %.0f", angle, d.yawDelta)); d.scaffoldStreak = 0; }
    }
}
