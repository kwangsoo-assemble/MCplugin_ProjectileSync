package kr.asmbl.projectilesync;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

/**
 * 빠른 투사체(축마다 3.9 블록/틱을 넘는 것)의 진짜 위치 · 속도를 projectile_sync 모드가 있는 클라에 보낸다.
 *
 * <p>바닐라 패킷은 그대로 둔다 — 모드 없는 클라는 지금과 같다. 진짜 값은 바닐라 패킷이 이미 연결에 오른 뒤
 * 다음 틱 시작에 보내므로 늘 그 뒤에 도착한다. 1틱 늦는 만큼 어긋난 자리는 위치를 함께 보내 맞춘다.
 * 모드 없는 클라에는 Bukkit 이 채널을 안 보내니 아무것도 가지 않는다.
 */
public final class ProjectileSyncPlugin extends JavaPlugin {

    private final MotionQueue queue = new MotionQueue();
    private ProtocolManager protocol;
    private boolean debug;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        debug = getConfig().getBoolean("debug", false);
        protocol = ProtocolLibrary.getProtocolManager();
        getServer().getMessenger().registerOutgoingPluginChannel(this, MotionCodec.CHANNEL);
        protocol.addPacketListener(new MotionListener(this, queue));
        Bukkit.getScheduler().runTaskTimer(this, this::drain, 1L, 1L);
    }

    @Override
    public void onDisable() {
        if (protocol != null) {
            protocol.removePacketListeners(this);
        }
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);
    }

    /** 메인 스레드 · 매 틱 시작 */
    private void drain() {
        if (queue.size() == 0) {
            return;
        }
        for (MotionQueue.Key key : queue.takeAll()) {
            Player player = Bukkit.getPlayer(key.player());
            if (player == null || !player.getListeningPluginChannels().contains(MotionCodec.CHANNEL)) {
                continue;
            }
            Entity entity;
            try {
                entity = protocol.getEntityFromID(player.getWorld(), key.entityId());
            } catch (RuntimeException e) {
                continue;
            }
            if (!(entity instanceof Projectile) || !entity.isValid()) {
                continue;
            }
            Location at = entity.getLocation();
            Vector v = entity.getVelocity();
            player.sendPluginMessage(this, MotionCodec.CHANNEL,
                    MotionCodec.encode(key.entityId(), at.getX(), at.getY(), at.getZ(), v.getX(), v.getY(), v.getZ()));
            if (debug) {
                getLogger().info(String.format("보냄 %s → %s #%d 속도 (%.3f, %.3f, %.3f)",
                        entity.getType().name(), player.getName(), key.entityId(), v.getX(), v.getY(), v.getZ()));
            }
        }
    }
}
