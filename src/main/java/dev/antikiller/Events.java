package dev.antikiller;

import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleExitEvent;

public final class Events implements Listener {
    private final AntiKiller plugin;
    Events(AntiKiller plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void hit(EntityDamageByEntityEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
            || !(e.getDamager() instanceof Player p) || !(e.getEntity() instanceof Player victim)
            || victim.isDead() || victim.isInsideVehicle()) return;
        plugin.run(p, (c, d) -> c.attack(p, d, victim));
        plugin.data(p).lastAttack = System.currentTimeMillis();
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void place(BlockPlaceEvent e) { plugin.run(e.getPlayer(), (c, d) -> c.place(e.getPlayer(), d, e)); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void dig(BlockDamageEvent e) {
        PlayerData d = plugin.data(e.getPlayer());
        d.digStart = System.currentTimeMillis();
        d.digBlock = e.getBlock().getLocation();
    }
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void breaking(BlockBreakEvent e) { plugin.run(e.getPlayer(), (c, d) -> c.breakBlock(e.getPlayer(), d, e)); }

    private void grace(Player p, long ms) {
        PlayerData d = plugin.data(p);
        d.grace(ms + Math.min(p.getPing(), 1000));
        d.timerSkipUntil = d.graceUntil;
        d.safe = null;
    }

    @EventHandler public void boat(org.bukkit.event.vehicle.VehicleMoveEvent e) {
        for (var passenger : e.getVehicle().getPassengers()) {
            if (passenger instanceof Player p) plugin.run(p, (c, d) -> c.vehicle(p, d, e));
            break; // только водитель
        }
    }

    @EventHandler public void join(PlayerJoinEvent e) {
        plugin.data(e.getPlayer()).transactions.clear(); // ping прошлой сессии уже не вернутся
        grace(e.getPlayer(), 4000);
    }
    @EventHandler(ignoreCancelled = true) public void teleport(PlayerTeleportEvent e) {
        PlayerData d = plugin.data(e.getPlayer());
        if (d.settingBack) { // короткая пауза: в пути ещё старые пакеты
            d.grace(100 + Math.min(e.getPlayer().getPing(), 500));
            d.lastDy = 0;
        }
        else grace(e.getPlayer(), 2000);
    }
    @EventHandler public void respawn(PlayerRespawnEvent e) { grace(e.getPlayer(), 3000); }
    @EventHandler public void world(PlayerChangedWorldEvent e) { grace(e.getPlayer(), 3000); }
    @EventHandler public void mode(PlayerGameModeChangeEvent e) { grace(e.getPlayer(), 2000); }
    @EventHandler public void flight(PlayerToggleFlightEvent e) { grace(e.getPlayer(), 2000); }
    @EventHandler public void riptide(PlayerRiptideEvent e) { grace(e.getPlayer(), 5000); }
    @EventHandler public void glide(EntityToggleGlideEvent e) {
        if (e.getEntity() instanceof Player p) grace(p, 4000); // элитры: инерция после посадки
    }
    @EventHandler public void vehicle(VehicleExitEvent e) {
        if (e.getExited() instanceof Player p) grace(p, 3000); // лодка на льду
    }
    // взрывы толкают не через velocity-пакет
    @EventHandler(ignoreCancelled = true) public void explosion(EntityDamageEvent e) {
        var c = e.getCause();
        if (e.getEntity() instanceof Player p && (c == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
            || c == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION)) grace(p, 2500);
    }
}
