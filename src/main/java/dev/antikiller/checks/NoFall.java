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

public final class NoFall extends Check {
    public NoFall(AntiKiller plugin) { super(plugin, "nofall"); }

    @Override public void move(Player p, PlayerData d, Move m) {
        if (!m.hasPos() || !d.hasLast) return;
        Location l = new Location(p.getWorld(), m.x(), m.y(), m.z());
        if (Util.exemptMovement(p, d) || !Util.loaded(l)) { d.noFallTicks = 0; return; }
        boolean spoof = m.onGround() && m.y() - d.y < -0.3 && !Util.nearGround(p, l) && !Util.inSpecialBlock(l);
        d.noFallTicks = spoof ? d.noFallTicks + 1 : 0;
        if (d.noFallTicks >= 2) { flag(p, "fake onGround"); d.noFallTicks = 0; }
    }
}
