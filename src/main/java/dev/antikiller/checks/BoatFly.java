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
import org.bukkit.entity.Boat;
import org.bukkit.event.vehicle.VehicleMoveEvent;

public final class BoatFly extends Check {
    public BoatFly(AntiKiller plugin) { super(plugin, "boatfly"); }

    @Override public void vehicle(Player p, PlayerData d, VehicleMoveEvent e) {
        if (!(e.getVehicle() instanceof Boat boat)) return;
        Location to = e.getTo();
        boolean supported = false;
        for (double dx : new double[]{-0.7, 0, 0.7})
            for (double dz : new double[]{-0.7, 0, 0.7})
                for (double dy : new double[]{0.1, -0.6}) {
                    Block b = to.clone().add(dx, dy, dz).getBlock();
                    if (b.isLiquid() || !b.isPassable()) supported = true;
                }
        // падающая лодка нормальна; висящая или набирающая высоту нет
        boolean hover = !supported && to.getY() - e.getFrom().getY() >= -0.02;
        d.boatAir = hover ? d.boatAir + 1 : 0;
        if (d.boatAir > 20) {
            flag(p, "boat in air");
            d.boatAir = 0;
            if (plugin.getConfig().getBoolean("setback")) boat.eject();
        }
    }
}
