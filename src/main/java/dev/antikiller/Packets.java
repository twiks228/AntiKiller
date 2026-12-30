package dev.antikiller;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** Сетевой поток только читает пакеты и кладёт в очередь. Вся логика в главном потоке. */
public final class Packets extends PacketListenerAbstract {
    private static final int FIRST_ID = -1_000_000; // чтобы не пересекаться с другими плагинами
    private final AtomicInteger nextId = new AtomicInteger(FIRST_ID);
    private final Map<Integer, Consumer<PlayerData>> actions = new ConcurrentHashMap<>();
    private final AntiKiller plugin;
    private final ConcurrentLinkedQueue<Runnable> queue = new ConcurrentLinkedQueue<>();

    Packets(AntiKiller plugin) { super(PacketListenerPriority.MONITOR); this.plugin = plugin; }

    @Override public void onPacketReceive(PacketReceiveEvent e) {
        if (e.getUser() == null || e.getUser().getUUID() == null) return;
        UUID id = e.getUser().getUUID();
        if (e.getPacketType() == PacketType.Play.Client.PONG) {
            int pong = new WrapperPlayClientPong(e).getId();
            push(id, p -> {
                PlayerData d = plugin.data(p);
                int skipped = d.transactions.received(pong);
                if (skipped > 0) plugin.badPacket(p, "skipped pong x" + skipped);
                Consumer<PlayerData> action = actions.remove(pong);
                if (skipped >= 0 && action != null) action.accept(d);
            });
            return;
        }
        long time = System.currentTimeMillis();
        var type = e.getPacketType();
        if (WrapperPlayClientPlayerFlying.isFlying(type)) {
            var w = new WrapperPlayClientPlayerFlying(e);
            var l = w.getLocation();
            Move m = new Move(l.getX(), l.getY(), l.getZ(), l.getYaw(), l.getPitch(),
                w.isOnGround(), w.hasPositionChanged(), w.hasRotationChanged(), time);
            push(id, p -> plugin.handleMove(p, m));
        } else if (type == PacketType.Play.Client.ANIMATION) {
            push(id, p -> plugin.run(p, (c, d) -> c.swing(p, d, time)));
        } else if (type == PacketType.Play.Client.PLAYER_DIGGING) {
            DiggingAction a = new WrapperPlayClientPlayerDigging(e).getAction();
            push(id, p -> {
                PlayerData d = plugin.data(p);
                if (a == DiggingAction.START_DIGGING) d.digging = true;
                else if (a == DiggingAction.FINISHED_DIGGING || a == DiggingAction.CANCELLED_DIGGING) d.digging = false;
                else if (a == DiggingAction.DROP_ITEM || a == DiggingAction.DROP_ITEM_STACK) d.lastDrop = time;
            });
        } else if (type == PacketType.Play.Client.HELD_ITEM_CHANGE) {
            int slot = new WrapperPlayClientHeldItemChange(e).getSlot();
            if (slot < 0 || slot > 8) push(id, p -> plugin.badPacket(p, "slot " + slot));
        }
    }

    // регистрируем ping в порядке фактической отправки
    @Override public void onPacketSend(PacketSendEvent e) {
        if (e.getUser() == null || e.getUser().getUUID() == null) return;
        UUID id = e.getUser().getUUID();
        if (e.getPacketType() == PacketType.Play.Server.PING) {
            int ping = new WrapperPlayServerPing(e).getId();
            long now = System.currentTimeMillis();
            if (ping <= FIRST_ID) push(id, p -> plugin.data(p).transactions.sent(ping, now));
        } else if (e.getPacketType() == PacketType.Play.Server.EXPLOSION) {
            push(id, p -> plugin.data(p).grace(1500)); // в т.ч. заряд ветра
        } else if (e.getPacketType() == PacketType.Play.Server.ENTITY_VELOCITY) {
            var w = new WrapperPlayServerEntityVelocity(e);
            if (w.getEntityId() != e.getUser().getEntityId()) return;
            var v = w.getVelocity();
            double x = v.getX(), y = v.getY(), z = v.getZ();
            var user = e.getUser();
            // ping до и после velocity: клиент применил его между двумя ответами
            user.sendPacket(create(d -> d.startKnockback(x, y, z)));
            e.getTasksAfterSend().add(() -> user.sendPacket(create(PlayerData::confirmKnockback)));
        }
    }

    private WrapperPlayServerPing create(Consumer<PlayerData> action) {
        int id = nextId.getAndDecrement();
        if (action != null) actions.put(id, action);
        actions.keySet().removeIf(old -> old - id > 100_000); // без ответа: забываем
        return new WrapperPlayServerPing(id);
    }

    void ping(Player p, Consumer<PlayerData> action) {
        var user = PacketEvents.getAPI().getPlayerManager().getUser(p);
        if (user != null) user.sendPacket(create(action));
    }

    private interface Task { void run(Player p); }
    private void push(UUID id, Task task) {
        queue.add(() -> { Player p = Bukkit.getPlayer(id); if (p != null) task.run(p); });
    }

    void drain() {
        Runnable r;
        while ((r = queue.poll()) != null) {
            try { r.run(); }
            catch (Exception ex) { plugin.getLogger().warning("Check error: " + ex); }
        }
    }
}
