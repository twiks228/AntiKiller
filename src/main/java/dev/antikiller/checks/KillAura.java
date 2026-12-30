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

public final class KillAura extends Check {
    public KillAura(AntiKiller plugin) { super(plugin, "killaura"); }

    @Override public void attack(Player p, PlayerData d, Player victim) {
        long now = System.currentTimeMillis();
        if (p.isHandRaised()) flag(p, "attack while using item"); // щит, еда, лук
        double aim = Util.angle(p.getEyeLocation(), victim.getBoundingBox().getCenter());
        boolean moving = victim.isSprinting();
        d.preciseHits = moving && aim < 1.5 ? d.preciseHits + 1 : 0;
        if (d.preciseHits >= 8) { flag(p, "aim locked on center"); d.preciseHits = 0; }
        d.targets.put(victim.getUniqueId(), now);
        d.targets.values().removeIf(t -> now - t > 150);
        if (d.targets.size() >= 3) { flag(p, "multi-target " + d.targets.size()); d.targets.clear(); }
    }
    // идеально одинаковая скорость поворота во время боя
    @Override public void move(Player p, PlayerData d, Move m) {
        if (!m.hasRot() || m.time() - d.lastAttack > 1500) return;
        d.sameRotation = d.yawDelta > 2 && Math.abs(d.yawDelta - d.lastYawDelta) < 0.001 ? d.sameRotation + 1 : 0;
        d.lastYawDelta = d.yawDelta;
        if (d.sameRotation >= 6) { flag(p, "constant rotation"); d.sameRotation = 0; }
    }
}
