package dev.antikiller;

import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/** Базовый класс: проверка переопределяет только нужные ей методы. */
public abstract class Check {
    protected final AntiKiller plugin;
    public final String id;

    protected Check(AntiKiller plugin, String id) { this.plugin = plugin; this.id = id; }

    public boolean enabled() { return plugin.getConfig().getBoolean("checks." + id + ".enabled", true); }
    protected double num(String key, double def) { return plugin.getConfig().getDouble("checks." + id + "." + key, def); }
    protected void flag(Player p, String info) { plugin.violations().flag(p, this, info); }

    public void vehicle(Player p, PlayerData d, org.bukkit.event.vehicle.VehicleMoveEvent e) {}
    public void move(Player p, PlayerData d, Move m) {}

    /** Возврат на последнюю безопасную позицию, если setback: true. */
    protected void setback(Player p, PlayerData d) {
        if (!plugin.getConfig().getBoolean("setback") || d.safe == null || d.safe.getWorld() != p.getWorld()) return;
        var target = d.safe.clone();
        target.setYaw(d.yaw);
        target.setPitch(d.pitch);
        d.settingBack = true;
        try { p.teleport(target); } finally { d.settingBack = false; }

    }
    public void attack(Player p, PlayerData d, Player victim) {}
    public void swing(Player p, PlayerData d, long time) {}
    public void place(Player p, PlayerData d, BlockPlaceEvent e) {}
    public void breakBlock(Player p, PlayerData d, BlockBreakEvent e) {}
}

