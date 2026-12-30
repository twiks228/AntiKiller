package dev.antikiller;

import com.github.retrooper.packetevents.PacketEvents;
import dev.antikiller.checks.*;
import dev.antikiller.checks.Timer;
import java.io.File;
import java.util.*;
import java.util.function.BiConsumer;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiKiller extends JavaPlugin {
    private final Map<UUID, PlayerData> players = new HashMap<>();
    private List<Check> checks;
    private Violations violations;
    private LogStore logs;
    private Packets packets;
    private long lastSecond;
    private double tps = 20;
    private int ticks;
    private final Map<String, Integer> errors = new HashMap<>();

    Dashboard dashboard;
    private void validate() throws Exception {
        var c=new YamlConfiguration();
        c.load(new File(getDataFolder(),"config.yml"));
        if(!Set.of("auto","ru","en").contains(c.getString("language","auto")))throw new IllegalArgumentException("language");
        for(String k:List.of("setback","log"))if(c.contains(k)&&!c.isBoolean(k))throw new IllegalArgumentException(k);
        if(c.contains("disabled-worlds")&&!c.isList("disabled-worlds"))throw new IllegalArgumentException("disabled-worlds");
        if(c.contains("log-keep-days")&&(!c.isInt("log-keep-days")||c.getInt("log-keep-days")<1||c.getInt("log-keep-days")>3650))
            throw new IllegalArgumentException("log-keep-days: 1..3650");
        var checks=c.getConfigurationSection("checks");
        if(checks==null)throw new IllegalArgumentException("checks");
        for(String id:checks.getKeys(false))if(!checks.isConfigurationSection(id))throw new IllegalArgumentException(id);
        for(String k:c.getKeys(true)){
            if(c.isConfigurationSection(k))continue;
            if(k.endsWith(".enabled")){
                if(!c.isBoolean(k))throw new IllegalArgumentException(k);
            }else if(k.startsWith("checks.")||k.equals("alert-delay-seconds")||k.equals("high-ping-ms")){
                double x=c.getDouble(k,Double.NaN);
                if(!Double.isFinite(x)||x<0||x>1000000||k.endsWith(".alert-vl")&&x<1)throw new IllegalArgumentException(k);
            }
        }
    }
    @Override public void onEnable() {
        saveDefaultConfig(); try{validate();}catch(Exception ex){getLogger().severe("config.yml: "+ex);getServer().getPluginManager().disablePlugin(this);return;}
        try { logs = new LogStore(this); }
        catch (Exception e) {
            getLogger().severe("SQLite: " + e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        violations = new Violations(this);
        checks = List.of(new Reach(this), new Walls(this), new Angle(this), new KillAura(this),
            new AutoClicker(this), new Speed(this), new Fly(this), new NoFall(this), new Velocity(this),
            new Timer(this), new BadPackets(this), new Scaffold(this), new FastBreak(this),
            new FastPlace(this), new Nuker(this), new BoatFly(this), new Terrain(this));
        getServer().getPluginManager().registerEvents(new Events(this), this);
        dashboard=new Dashboard(this);getServer().getPluginManager().registerEvents(dashboard,this);var cmd = new Commands(this);
        getCommand("antikiller").setExecutor(cmd);
        getCommand("antikiller").setTabCompleter(cmd);
        packets = new Packets(this);
        PacketEvents.getAPI().getEventManager().registerListener(packets);
        lastSecond = System.currentTimeMillis();
        getServer().getScheduler().runTaskTimer(this, this::tick, 1, 1);
    }

    @Override public void onDisable() {
        if (packets != null) PacketEvents.getAPI().getEventManager().unregisterListener(packets);
        if(dashboard!=null)dashboard.close();if (logs != null) logs.close();
    }

    private void tick() {
        packets.drain();
        long now = System.currentTimeMillis();
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerData d = data(p);
            d.history.addLast(new PlayerData.Snapshot(now, p.getLocation()));
            while (d.history.size() > 40) d.history.removeFirst();
        }
        if (++ticks % 20 != 0) return;
        for (Player p : Bukkit.getOnlinePlayers()) {
            packets.ping(p, null);
            if (data(p).transactions.timedOut(now, 30_000)) {
                badPacket(p, "no pong for 30s");
                data(p).transactions.clear();
            }
        }
        tps = Math.min(20, 20000.0 / Math.max(1, now - lastSecond));
        lastSecond = now;
        violations.decay();
        players.entrySet().removeIf(en -> {
            if (Bukkit.getPlayer(en.getKey()) != null) { en.getValue().offlineSince = 0; return false; }
            if (en.getValue().offlineSince == 0) en.getValue().offlineSince = now;
            return now - en.getValue().offlineSince > 1_800_000; // VL помним 30 минут после выхода
        });
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerData d = data(p);
            if (eligible(p) && p.getPing() > getConfig().getInt("high-ping-ms", 250) && now - d.lastHighPing > 60_000) {
                d.lastHighPing = now;
                violations.broadcast(p, p.getName() + " • high ping " + p.getPing() + " ms");
            }
        }
    }

    public boolean reload() {
        try { validate(); }
        catch (Exception e) { getLogger().warning("Config: " + e.getMessage()); return false; }
        reloadConfig();
        errors.clear();
        return true;
    }

    private boolean eligible(Player p) {
        return p.getGameMode() == GameMode.SURVIVAL && !p.isDead() && !p.hasPermission("antikiller.bypass")
            && !getConfig().getStringList("disabled-worlds").contains(p.getWorld().getName());
    }

    public void run(Player p, BiConsumer<Check, PlayerData> action) {
        if (!eligible(p)) return;
        PlayerData d = data(p);
        for (Check c : checks) {
            if (!c.enabled() || errors.getOrDefault(c.id, 0) >= 20) continue;
            try { action.accept(c, d); }
            catch (Exception | LinkageError ex) { // LinkageError: API другой версии сервера
                int n = errors.merge(c.id, 1, Integer::sum);
                if (n == 1) getLogger().log(java.util.logging.Level.WARNING, "Check " + c.id + " failed", ex);
                if (n == 20) getLogger().severe("Check " + c.id + " disabled after 20 errors");
            }
        }
    }

    void handleMove(Player p, Move m) {
        PlayerData d = data(p);
        if (m.hasRot()) {
            d.yawDelta = Math.abs(((m.yaw() - d.yaw) % 360 + 540) % 360 - 180);
            d.yaw = m.yaw();
            d.pitch = m.pitch();
        } else d.yawDelta = 0;
        run(p, (c, data) -> c.move(p, data, m));
        if (d.kbPending && d.kbConfirmed && --d.kbLeft <= 0) d.kbPending = false;
        if (m.hasPos()) {
            if (d.hasLast) { d.lastDy = m.y() - d.y; d.lastH = Math.hypot(m.x() - d.x, m.z() - d.z); }
            d.x = m.x(); d.y = m.y(); d.z = m.z();
            d.hasLast = true;
        } else { d.lastDy = 0; d.lastH = 0; } // тик без перемещения
    }

    void badPacket(Player p, String info) {
        if (!eligible(p)) return;
        for (Check c : checks) if (c.id.equals("badpackets") && c.enabled()) violations.flag(p, c, info);
    }

    List<String> status() {
        List<String> out = new ArrayList<>();
        out.add("AntiKiller " + getDescription().getVersion() + " • " + Bukkit.getBukkitVersion()
            + String.format(Locale.ROOT, " • TPS %.1f", tps));
        for (Check c : checks) {
            int n = errors.getOrDefault(c.id, 0);
            out.add(c.id + ": " + (!c.enabled() ? "off" : n >= 20 ? "DISABLED (errors)" : n > 0 ? "errors " + n : "ok"));
        }
        return out;
    }

    public PlayerData data(Player p) { return players.computeIfAbsent(p.getUniqueId(), k -> new PlayerData()); }
    Collection<PlayerData> allData() { return players.values(); }
    List<Check> checks() { return checks; }
    public Violations violations() { return violations; }
    LogStore logs() { return logs; }
    double tps() { return tps; }
}

