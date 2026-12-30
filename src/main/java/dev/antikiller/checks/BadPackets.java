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

public final class BadPackets extends Check {
    public BadPackets(AntiKiller plugin) { super(plugin, "badpackets"); }

    @Override public void move(Player p, PlayerData d, Move m) {
        if (m.hasRot() && (!Float.isFinite(m.yaw()) || !Float.isFinite(m.pitch()) || Math.abs(m.pitch()) > 90.01))
            flag(p, "pitch " + m.pitch());
        if (m.hasPos() && (!Double.isFinite(m.x()) || !Double.isFinite(m.y()) || !Double.isFinite(m.z())))
            flag(p, "invalid position");
    }
}
