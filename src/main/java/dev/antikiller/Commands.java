package dev.antikiller;

import java.util.*;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class Commands implements TabExecutor {
    private final AntiKiller plugin;
    Commands(AntiKiller plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        var v = plugin.violations();
        String op = a.length == 0 ? "help" : a[0].toLowerCase(Locale.ROOT);
        if (!s.hasPermission(op.equals("reload") ? "antikiller.reload" : "antikiller.staff")) {
            s.sendMessage(v.tr(s, "No permission", "Нет прав"));
        } else if(op.equals("menu") && s instanceof Player staff){plugin.dashboard.open(staff,0);} else if (op.equals("alerts") && s instanceof Player p) {
            s.sendMessage(v.toggleAlerts(p) ? v.tr(s, "Alerts on", "Уведомления включены")
                : v.tr(s, "Alerts off", "Уведомления выключены"));
        } else if (op.equals("reload")) {
            s.sendMessage(plugin.reload() ? v.tr(s, "Settings loaded", "Настройки загружены")
                : v.tr(s, "Invalid config, see console", "Ошибка в настройках, см. консоль"));
        } else if (op.equals("status")) {
            plugin.status().forEach(s::sendMessage);
        } else if (op.equals("info") && a.length == 2) {
            Player p = Bukkit.getPlayerExact(a[1]);
            if (p == null || s instanceof Player viewer && !viewer.canSee(p)) s.sendMessage(v.tr(s, "Player not found", "Игрок не найден"));
            else {
                s.sendMessage("§b" + p.getName() + " §7• " + p.getPing() + " ms");
                if(plugin.data(p).vl.isEmpty())s.sendMessage(v.tr(s,"No active flags","Нет активных сигналов"));plugin.data(p).vl.forEach((k, x) -> s.sendMessage(String.format(Locale.ROOT, "§7%s §fVL %.1f", k, x)));
            }
        } else if (op.equals("logs") && (a.length == 2 || a.length==3 && a[2].matches("[1-9][0-9]{0,3}"))) {
            int page=a.length==3?Integer.parseInt(a[2]):1; plugin.logs().recent(a[1],page,list -> { if(!s.hasPermission("antikiller.staff")||s instanceof Player viewer&&!viewer.isOnline())return;s.sendMessage("§b"+a[1]+" §8• §7"+page);
                if (list.isEmpty()) s.sendMessage(v.tr(s, "No records", "Записей нет"));
                else list.forEach(s::sendMessage);
            });
        } else {
            s.sendMessage("§3◆ §bAntiKiller §8• §7"+v.tr(s,"Manual review","Ручная проверка"));
            s.sendMessage("§b/ak menu §7"+v.tr(s,"Online dashboard","Панель игроков"));
            s.sendMessage("§b/ak alerts §7"+v.tr(s,"Toggle alerts","Переключить уведомления"));
            s.sendMessage("§b/ak status §7"+v.tr(s,"Check health","Состояние проверок"));
            s.sendMessage("§b/ak info Steve §7"+v.tr(s,"Active flags","Активные сигналы"));
            s.sendMessage("§b/ak logs Steve 2 §7"+v.tr(s,"History, page 2","История, страница 2"));
            if(s.hasPermission("antikiller.reload"))s.sendMessage("§b/ak reload §7"+v.tr(s,"Validate and reload","Проверить и применить настройки"));
        }
        return true;
    }

    @Override public List<String> onTabComplete(CommandSender s, Command c, String label, String[] a) {
        if(!s.hasPermission("antikiller.staff"))return s.hasPermission("antikiller.reload")&&a.length==1?List.of("reload"):List.of(); if (a.length == 2 && (a[0].equalsIgnoreCase("info") || a[0].equalsIgnoreCase("logs"))) return null;
        if (a.length != 1) return List.of();
        return List.of("menu","help","alerts", "status", "info", "logs", "reload").stream().filter(k->!k.equals("reload")||s.hasPermission("antikiller.reload"))
            .filter(k -> k.startsWith(a[0].toLowerCase(Locale.ROOT))).toList();
    }
}

