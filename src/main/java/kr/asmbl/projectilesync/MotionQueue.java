package kr.asmbl.projectilesync;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 패킷 리스너(어느 스레드든)가 «이 플레이어에게 이 엔티티의 잘린 속도가 나갔다» 를 넣고,
 * 메인 스레드가 다음 틱 시작에 꺼내 진짜 값을 보낸다.
 * 같은 틱에 같은 쌍이 여러 번 들어와도(묶음 패킷 + 낱개 패킷 둘 다 잡혀도) 한 번만 보낸다.
 */
final class MotionQueue {

    record Key(UUID player, int entityId) {}

    private final Set<Key> pending = ConcurrentHashMap.newKeySet();

    void add(UUID player, int entityId) {
        pending.add(new Key(player, entityId));
    }

    List<Key> takeAll() {
        List<Key> out = new ArrayList<>(pending.size());
        Iterator<Key> it = pending.iterator();
        while (it.hasNext()) {
            out.add(it.next());
            it.remove();
        }
        return out;
    }

    int size() {
        return pending.size();
    }
}
