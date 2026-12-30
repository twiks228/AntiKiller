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

public final class Timer extends Check {
    public Timer(AntiKiller plugin) { super(plugin, "timer"); }

    @Override public void move(Player p, PlayerData d, Move m) {
        if (m.time() < d.timerSkipUntil || p.isInsideVehicle()) { d.lastPacket = 0; d.balance = 0; return; }
        if (d.lastPacket != 0) d.balance = Math.max(-1000, d.balance + 50 - (m.time() - d.lastPacket));
        d.lastPacket = m.time();
        if (d.balance > num("max-balance-ms", 250)) {
            flag(p, String.format("balance %.0f ms", d.balance));
            d.balance = 0;
        }
    }
}
