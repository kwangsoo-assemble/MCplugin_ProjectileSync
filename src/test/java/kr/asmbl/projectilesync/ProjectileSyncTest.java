package kr.asmbl.projectilesync;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectileSyncTest {

    /** 클라 모드 시험과 같은 바이트 — 두 쪽이 이 문자열로 맞춘다(하네스 tests/projectile_sync/golden.txt) */
    static final String GOLDEN = "01"
            + "0000303a"
            + "4059000000000000" + "4050400000000000" + "c06f400000000000"
            + "4018000000000000" + "3fe0000000000000" + "c028000000000000";

    @Test
    void clampDetection() {
        assertFalse(Clamp.hit(3.0, -0.5, 0.0), "보통 활(약 3.0)은 대상이 아니다");
        assertFalse(Clamp.hit(31199 / 8000.0, 0, 0), "패킷이 담을 수 있는 3.9 바로 아래 값");
        assertTrue(Clamp.hit(31200 / 8000.0, 0, 0), "short 31200 / 8000 = 3.9");
        assertTrue(Clamp.hit(0, -31200 / 8000.0, 0), "음수 축도");
        assertTrue(Clamp.hit(0, 0, 3.9));
    }

    @Test
    void codecBytes() {
        byte[] b = MotionCodec.encode(12346, 100.0, 65.0, -250.0, 6.0, 0.5, -12.0);
        assertEquals(MotionCodec.SIZE, b.length);
        assertEquals(GOLDEN, HexFormat.of().formatHex(b));
        ByteBuffer buf = ByteBuffer.wrap(b);
        assertEquals(1, buf.get());
        assertEquals(12346, buf.getInt());
        assertEquals(100.0, buf.getDouble());
    }

    @Test
    void queueDeduplicatesWithinTick() {
        MotionQueue q = new MotionQueue();
        UUID a = UUID.randomUUID();
        q.add(a, 7);
        q.add(a, 7);
        q.add(a, 8);
        q.add(UUID.randomUUID(), 7);
        assertEquals(3, q.takeAll().size());
        assertEquals(0, q.size());
    }
}
