package kr.asmbl.projectilesync;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

/**
 * 잘린 속도를 담은 패킷이 나가는 것을 알아채 큐에 넣기만 한다.
 *
 * <p>이 메서드가 어느 스레드에서 도는지 모른다 — 그래서 월드 · 엔티티는 읽지 않고 패킷 안 값만 읽는다.
 * 바닐라는 첫 만남과 일부 속도 갱신을 ClientboundBundlePacket 으로 묶는다. ProtocolLib 이 묶음 안 패킷마다
 * 리스너를 부르는지 몰라 묶음도 듣고 안을 훑는다 — 둘 다 잡혀도 큐가 한 번으로 줄인다.
 * 패킷을 못 읽으면 아무것도 안 한다(바닐라 패킷은 그대로 나간다) · 경고는 한 번만.
 */
final class MotionListener extends PacketAdapter {

    private static final String ADD_ENTITY = "ClientboundAddEntityPacket";
    private static final String SET_MOTION = "ClientboundSetEntityMotionPacket";

    private final MotionQueue queue;
    private final Map<Class<?>, Reader> readers = new ConcurrentHashMap<>();
    private final AtomicBoolean warned = new AtomicBoolean();
    private final AtomicBoolean seenDirect = new AtomicBoolean();
    private final AtomicBoolean seenBundle = new AtomicBoolean();
    private volatile Method subPackets;

    MotionListener(Plugin plugin, MotionQueue queue) {
        super(plugin, ListenerPriority.MONITOR,
                PacketType.Play.Server.SPAWN_ENTITY,
                PacketType.Play.Server.ENTITY_VELOCITY,
                PacketType.Play.Server.BUNDLE);
        this.queue = queue;
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        if (event.isCancelled()) {
            return;
        }
        try {
            Player player = event.getPlayer();
            Object handle = event.getPacket().getHandle();
            if (event.getPacketType() == PacketType.Play.Server.BUNDLE) {
                for (Object sub : subPackets(handle)) {
                    if (check(player, sub)) {
                        announce(seenBundle, "묶음 패킷 안에서");
                    }
                }
            } else if (check(player, handle)) {
                announce(seenDirect, "낱개 패킷(" + event.getPacketType().name() + ")에서");
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (warned.compareAndSet(false, true)) {
                plugin.getLogger().log(Level.WARNING, "속도 패킷을 못 읽었다 — 그 패킷은 그대로 보낸다", e);
            }
        }
    }

    /** 잘린 속도면 큐에 넣고 true */
    private boolean check(Player player, Object packet) throws ReflectiveOperationException {
        String name = packet.getClass().getSimpleName();
        if (!name.equals(ADD_ENTITY) && !name.equals(SET_MOTION)) {
            return false;
        }
        Reader r = readers.get(packet.getClass());
        if (r == null) {
            r = new Reader(packet.getClass());
            readers.put(packet.getClass(), r);
        }
        if (!Clamp.hit(r.xa(packet), r.ya(packet), r.za(packet))) {
            return false;
        }
        queue.add(player.getUniqueId(), r.id(packet));
        return true;
    }

    private Iterable<?> subPackets(Object bundle) throws ReflectiveOperationException {
        Method m = subPackets;
        if (m == null) {
            m = bundle.getClass().getMethod("subPackets");
            subPackets = m;
        }
        return (Iterable<?>) m.invoke(bundle);
    }

    /** T4 에서 «어느 길로 · 어느 스레드에서» 잡히는지 확인하려고 길마다 처음 한 번만 콘솔에 남긴다 */
    private void announce(AtomicBoolean flag, String where) {
        if (flag.compareAndSet(false, true)) {
            plugin.getLogger().info("잘린 속도를 처음 잡았다 — " + where + " · 스레드 " + Thread.currentThread().getName());
        }
    }

    /** 서버 내부 패킷 클래스를 모장 이름으로 읽는다 — paper-api 에는 없다(SilentSteps 와 같은 길) */
    private static final class Reader {
        private final Method id;
        private final Method xa;
        private final Method ya;
        private final Method za;

        Reader(Class<?> c) throws ReflectiveOperationException {
            id = c.getMethod("getId");
            xa = c.getMethod("getXa");
            ya = c.getMethod("getYa");
            za = c.getMethod("getZa");
        }

        int id(Object p) throws ReflectiveOperationException {
            return (int) id.invoke(p);
        }

        double xa(Object p) throws ReflectiveOperationException {
            return (double) xa.invoke(p);
        }

        double ya(Object p) throws ReflectiveOperationException {
            return (double) ya.invoke(p);
        }

        double za(Object p) throws ReflectiveOperationException {
            return (double) za.invoke(p);
        }
    }
}
