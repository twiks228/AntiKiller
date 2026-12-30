package dev.antikiller;

import java.io.File;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/** SQLite в отдельном потоке, чтобы не тормозить сервер. Драйвер уже есть в Spigot. */
public final class LogStore {
    private final AntiKiller plugin;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private Connection db;

    LogStore(AntiKiller plugin) throws SQLException {
        this.plugin = plugin;
        plugin.getDataFolder().mkdirs();
        db = DriverManager.getConnection("jdbc:sqlite:" + new File(plugin.getDataFolder(), "logs.db").getAbsolutePath());
        try (Statement s = db.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS logs(time INTEGER, uuid TEXT, name TEXT, chk TEXT, vl REAL,"
                + " info TEXT, world TEXT, x REAL, y REAL, z REAL, ping INTEGER, tps REAL)");
            long keep = plugin.getConfig().getLong("log-keep-days", 14) * 86_400_000L;
            s.execute("DELETE FROM logs WHERE time < " + (System.currentTimeMillis() - keep));
            s.execute("CREATE INDEX IF NOT EXISTS logs_name_ci ON logs(name COLLATE NOCASE, time)");
        }
    }

    void add(Player p, String check, double vl, String info, double tps) {
        Location l = p.getLocation();
        Object[] row = {System.currentTimeMillis(), p.getUniqueId().toString(), p.getName(), check, vl, info,
            l.getWorld().getName(), l.getX(), l.getY(), l.getZ(), p.getPing(), tps};
        io.execute(() -> {
            try (PreparedStatement s = db.prepareStatement("INSERT INTO logs VALUES(?,?,?,?,?,?,?,?,?,?,?,?)")) {
                for (int i = 0; i < row.length; i++) s.setObject(i + 1, row[i]);
                s.executeUpdate();
            } catch (SQLException e) { plugin.getLogger().warning("Log write: " + e.getMessage()); }
        });
    }

    void recent(String name, int page, Consumer<List<String>> done) {
        io.execute(() -> {
            List<String> out = new ArrayList<>();
            try (PreparedStatement s = db.prepareStatement(
                    "SELECT * FROM logs WHERE name = ? COLLATE NOCASE ORDER BY time DESC,rowid DESC LIMIT 10 OFFSET ?")) {
                s.setString(1, name); s.setInt(2,(page-1)*10);
                try (ResultSet r = s.executeQuery()) {
                    while (r.next()) out.add(String.format(Locale.ROOT, "%s %s VL %.1f %s [%s %.0f %.0f %.0f] %dms TPS %.1f",
                        new SimpleDateFormat("dd.MM HH:mm:ss").format(new java.util.Date(r.getLong("time"))),
                        r.getString("chk"), r.getDouble("vl"), r.getString("info"), r.getString("world"),
                        r.getDouble("x"), r.getDouble("y"), r.getDouble("z"), r.getInt("ping"), r.getDouble("tps")));
                }
            } catch (SQLException e) { plugin.getLogger().warning("Log read: " + e.getMessage()); }
            if(plugin.isEnabled())Bukkit.getScheduler().runTask(plugin, () -> done.accept(out));
        });
    }

    void close() {
        io.execute(()->{try{db.close();}catch(SQLException e){plugin.getLogger().warning(e.toString());}});io.shutdown();
        try { if(!io.awaitTermination(15, TimeUnit.SECONDS))plugin.getLogger().warning("Pending log writes still draining"); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        
    }
}

