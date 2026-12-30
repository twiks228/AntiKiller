package dev.antikiller;

import java.util.*;
import org.bukkit.Location;

public final class PlayerData {
    public record Snapshot(long time, Location loc) {}

    public final Map<String, Double> vl = new HashMap<>();
    public final Map<String, Long> alerted = new HashMap<>();
    public final Deque<Snapshot> history = new ArrayDeque<>();

    // движение
    public boolean hasLast;
    public double x, y, z, lastDy;
    public float yaw, pitch, yawDelta;
    public long graceUntil, iceUntil, lastHighPing;
    public double speedSum; public int speedTicks;
    public int airTicks, noFallTicks;
    public double velocityY, velocityStartY, velocityBest; public int velocityTicks;
    // предсказание движения
    public double lastH, prevSlip = 1, speedBuffer, flyBuffer;
    public long specialUntil;
    public org.bukkit.Location safe; public boolean settingBack;
    // отбрасывание
    public final Transactions transactions = new Transactions();
    public boolean kbConfirmed, kbSkip; public int kbLeft;
    public double kbX, kbY, kbZ, kbBest; public long kbUntil; public boolean kbPending; public double kbRise;
    public int boatAir, preciseHits, terrainTicks; public double terrainBuffer; public long offlineSince;
    // timer
    public long lastPacket, timerSkipUntil; public double balance;
    // бой
    public long lastSwing, lastDrop, lastAttack; public boolean digging;
    public final List<Long> clicks = new ArrayList<>();
    public final Map<UUID, Long> targets = new HashMap<>();
    public float lastYawDelta; public int sameRotation;
    // блоки
    public long digStart; public Location digBlock;
    public final Deque<Long> places = new ArrayDeque<>();
    public final Deque<Long> breaks = new ArrayDeque<>();
    public int scaffoldStreak;

    public void grace(long ms) {
        graceUntil = Math.max(graceUntil, System.currentTimeMillis() + ms);
        hasLast = false; lastH = 0; prevSlip = 1; speedBuffer = 0; flyBuffer = 0; kbUntil = 0; kbPending = false; kbConfirmed = false; speedSum = 0; speedTicks = 0; airTicks = 0; noFallTicks = 0;
    }
    public void startKnockback(double vx, double vy, double vz) {
        kbX = vx; kbY = vy; kbZ = vz; kbBest = 0; kbRise = 0;
        kbPending = true; kbConfirmed = false; kbSkip = false;
    }
    /** Клиент точно получил velocity: остаётся 3 пакета движения. */
    public void confirmKnockback() { if (kbPending) { kbConfirmed = true; kbLeft = 3; } }

    public boolean inGrace() { return System.currentTimeMillis() < graceUntil; }

    /** Количество событий за последнюю секунду, включая текущее. */
    public static int perSecond(Deque<Long> q) {
        long now = System.currentTimeMillis();
        q.addLast(now);
        while (now - q.peekFirst() > 1000) q.removeFirst();
        return q.size();
    }
}
