package kr.asmbl.projectilesync;

/**
 * 바닐라 1.21.8 은 엔티티 속도를 축마다 ±3.9 블록/틱으로 자른 뒤 ×8000 해 short 로 보낸다
 * (ClientboundSetEntityMotionPacket · ClientboundAddEntityPacket 생성자).
 * 패킷에 담긴 값이 그 끝에 닿았으면 진짜 속도는 더 크다 — 그때만 진짜 값을 따로 보낸다.
 */
final class Clamp {

    static final double LIMIT = 3.9;
    /** 31200 / 8000 = 3.9 가 정확히 나오지만 부동소수 오차만큼은 받아 준다 */
    static final double EPS = 1e-4;

    private Clamp() {}

    static boolean hit(double xa, double ya, double za) {
        return Math.abs(xa) >= LIMIT - EPS || Math.abs(ya) >= LIMIT - EPS || Math.abs(za) >= LIMIT - EPS;
    }
}
