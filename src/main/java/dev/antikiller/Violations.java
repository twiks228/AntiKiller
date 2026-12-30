package dev.antikiller;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public final class Violations {
    private final AntiKiller plugin;
    private final NamespacedKey silentKey;

    Violations(AntiKiller plugin) {
        this.plugin = plugin;
        this.silentKey = new NamespacedKey(plugin, "silent");
    }

    public String tr(CommandSender s, String en, String ru) {
        String lang = plugin.getConfig().getString("language", "auto");
        return lang.equals("ru") || lang.equals("auto") && s instanceof Player p && p.getLocale().startsWith("ru") ? ru : en;
    }

    public boolean toggleAlerts(Player p) {
        var data = p.getPersistentDataContainer();
        if (data.has(silentKey, PersistentDataType.BYTE)) { data.remove(silentKey); return true; }
        data.set(silentKey, PersistentDataType.BYTE, (byte) 1);
        return false;
    }

    public void flag(Player p, Check check, String info) {
        PlayerData d = plugin.data(p);
        double vl = d.vl.merge(check.id, 1.0, Double::sum);
        plugin.logs().add(p, check.id, vl, info, plugin.tps());
        if (vl < check.num("alert-vl", 3)) return;
        long now = System.currentTimeMillis();
        if (now - d.alerted.getOrDefault(check.id, 0L) < plugin.getConfig().getDouble("alert-delay-seconds", 5) * 1000) return;
        d.alerted.put(check.id, now);
        String msg = String.format(Locale.ROOT, "%s • %s • VL %.1f • %s • %d ms • TPS %.1f",
            p.getName(), check.id, vl, info, p.getPing(), plugin.tps());
        if (plugin.getConfig().getBoolean("log")) plugin.getLogger().info(msg);
        broadcast(p, msg);
    }

    public void broadcast(Player target, String msg) {
        for (Player v : Bukkit.getOnlinePlayers()) {
            if (v.hasPermission("antikiller.staff") && v.canSee(target)
                && !v.getPersistentDataContainer().has(silentKey, PersistentDataType.BYTE))
                v.sendMessage("§3[AK] §e" + tr(v, "Review", "Проверить") + " §f" + msg);
        }
    }

    /** Вызывается раз в секунду. */
    void decay() {
        for (PlayerData d : plugin.allData())
            for (Check c : plugin.checks())
                d.vl.computeIfPresent(c.id, (k, v) -> v - c.num("decay", 0.1) <= 0 ? null : v - c.num("decay", 0.1));
    }
}
