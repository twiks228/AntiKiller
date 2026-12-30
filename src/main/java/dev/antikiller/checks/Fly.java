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

public final class Fly extends Check {
    public Fly(AntiKiller plugin) { super(plugin, "fly"); }

    // в воздухе: следующая скорость не больше (прошлая - 0.08) * 0.98
    @Override public void move(Player p, PlayerData d, Move m) {
        if (!m.hasPos() || !d.hasLast) return;
        Location to = new Location(p.getWorld(), m.x(), m.y(), m.z());
        Location from = new Location(p.getWorld(), d.x, d.y, d.z);
        if (!Util.loaded(to) || !Util.loaded(from)) return;
        if (Util.exemptMovement(p, d) || Util.special(p, d, to, m.time())
            || p.hasPotionEffect(PotionEffectType.SLOW_FALLING)) { d.flyBuffer = 0; return; }
        boolean fromGround = Util.onGround(p, from), toGround = Util.onGround(p, to);
        var jump = p.getPotionEffect(PotionEffectType.JUMP_BOOST);
        double jumpV = 0.42 + (jump == null ? 0 : (jump.getAmplifier() + 1) * 0.1);
        double dy = m.y() - d.y;
        double max = fromGround ? Math.max(jumpV, 0.6) : Physics.airDy(d.lastDy);
        if (d.kbPending) max = Math.max(max, d.kbY);
        max += num("tolerance", 0.03);
        boolean bad = dy > max && (fromGround || !toGround);
        d.flyBuffer = Physics.buffer(d.flyBuffer, bad ? dy - max : 0, 0.005);
        if (d.flyBuffer > num("buffer", 0.3)) {
            flag(p, String.format("dy %.3f > %.3f", dy, max));
            d.flyBuffer = 0;
            setback(p, d);
        } else if (!bad && toGround) d.safe = to.clone();
    }
}
