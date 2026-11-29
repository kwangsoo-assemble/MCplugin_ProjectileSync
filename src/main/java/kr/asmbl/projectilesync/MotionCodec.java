package kr.asmbl.projectilesync;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * 채널 projectile_sync:motion 본문 — 클라 모드 MotionPayload 와 바이트가 같아야 한다.
 * byte 판(1) · int 엔티티 id · double x y z · double vx vy vz = 53 바이트 · 빅엔디언.
 */
final class MotionCodec {

    static final String CHANNEL = "projectile_sync:motion";
    static final byte VERSION = 1;
    static final int SIZE = 1 + 4 + 8 * 6;

    private MotionCodec() {}

    static byte[] encode(int id, double x, double y, double z, double vx, double vy, double vz) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(SIZE);
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeByte(VERSION);
            out.writeInt(id);
            out.writeDouble(x);
            out.writeDouble(y);
            out.writeDouble(z);
            out.writeDouble(vx);
            out.writeDouble(vy);
            out.writeDouble(vz);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }
}
