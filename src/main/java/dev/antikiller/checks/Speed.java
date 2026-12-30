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

public final class Speed extends Check {
    public Speed(AntiKiller plugin) { super(plugin, "speed"); }

    // верхняя граница: прошлая скорость * трение + ускорение этого тика
    @Override public void move(Player p, PlayerData d, Move m) {
        if (!m.hasPos() || !d.hasLast) return;
        Location to = new Location(p.getWorld(), m.x(), m.y(), m.z());
        Location from = new Location(p.getWorld(), d.x, d.y, d.z);
        if (!Util.loaded(to) || !Util.loaded(from)) return;
        boolean ground = Util.onGround(p, from);
        double slip = ground ? Util.slip(from) : 1;
        double friction = d.prevSlip * 0.91;
        d.prevSlip = slip;
        if (Util.exemptMovement(p, d) || Util.special(p, d, to, m.time())) { d.speedBuffer = 0; return; }
        var attr = p.getAttribute(Attribute.MOVEMENT_SPEED);
        double speed = attr == null ? 0.13 : Math.max(0.13, attr.getValue());
        double accel = ground ? Physics.groundAccel(speed, slip) : 0.026;
        double max = Physics.maxHorizontal(d.lastH, friction, accel) + num("tolerance", 0.03);
        if (ground && m.y() - d.y > 0.2) max += 0.2; // прыжок в спринте
        if (d.kbPending) max = Math.max(max, Math.hypot(d.kbX, d.kbZ) + accel + 0.05);
        double h = Math.hypot(m.x() - d.x, m.z() - d.z);
        d.speedBuffer = Physics.buffer(d.speedBuffer, h - max, 0.01);
        if (d.speedBuffer > num("buffer", 0.4)) {
            flag(p, String.format("%.3f > %.3f b/t", h, max));
            d.speedBuffer = 0;
            setback(p, d);
        }
    }
}
