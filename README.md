# MCplugin_ProjectileSync

> A **server plugin** that fixes fast projectiles appearing to curve on the client — Paper / Purpur **1.21.8**.
> Use it together with the client mod [MCmod_ProjectileSync](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync).
> Made with AI tools.

## At a glance

| Item | Value |
|---|---|
| Version | `0.1.0` |
| Requires | Paper / Purpur 1.21.8 · ProtocolLib `5.4.0` |
| Pair | client mod MCmod_ProjectileSync `0.1.0` (payload version 1) |

## Why

A vanilla 1.21.8 server **clamps entity velocity to ±3.9 blocks/tick per axis** when it sends it (entity spawn and velocity packets).
For a projectile faster than that, both the speed and the direction the client receives are wrong.
The client flies the projectile on its own with that wrong velocity, then snaps it to the server position when one arrives (every 20 ticks for arrows).
That is why fast arrows look like they curve.

## What it does

- When a packet carrying a clamped velocity goes out (via ProtocolLib, including packets inside bundles), it sends the projectile's **true position and velocity** again on the channel `projectile_sync:motion`.
- It sends at **the end of the same tick**, so it always arrives after the vanilla packet, at almost the same time.
- **Vanilla packets are left untouched.** Clients without the mod get nothing — joining and what they see stay the same.
- Only projectiles (`Projectile`) are handled. Server-side hits and trajectories do not change.

## Config

`plugins/ProjectileSync/config.yml`

| Key | Default | Meaning |
|---|---|---|
| `debug` | `false` | when on, one console line per send |

The first catch on each path (single packet / bundle) is logged once with its thread name.

## Payload

`byte version (1)` · `int entity id` · `double x y z` · `double vx vy vz` — 53 bytes, big-endian.

## Build

JDK 21.

```bash
# install the ProtocolLib 5.4.0 jar into the local Maven repository (install-file), then
./mvnw package
# → target/projectilesync-0.1.0.jar
```

## License

MIT (`LICENSE`).

---

# 한국어

> 빠른 투사체가 클라이언트에서 휘어 보이며 날아가는 것을 고치는 **서버 플러그인**이다 — Paper · Purpur **1.21.8**.
> 클라이언트 모드 [MCmod_ProjectileSync](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync) 와 짝으로 쓴다.
> AI 도구로 만들었다.

## 한눈에

| 항목 | 값 |
|---|---|
| 버전 | `0.1.0` |
| 필요한 것 | Paper · Purpur 1.21.8 · ProtocolLib `5.4.0` |
| 짝 | 클라이언트 모드 MCmod_ProjectileSync `0.1.0`(본문 판 1) |

## 왜 필요한가

바닐라 1.21.8 서버는 엔티티 속도를 보낼 때 **축마다 ±3.9 블록/틱으로 자른다**(엔티티 생성 · 속도 패킷).
3.9 를 넘는 투사체는 클라이언트가 받는 속도의 크기와 방향이 모두 틀어진다.
클라이언트는 그 틀어진 속도로 투사체를 혼자 날리다가, 서버 위치가 오면(화살은 20틱마다) 그 자리로 튄다.
그래서 빠른 화살이 휘어 보이며 날아간다.

## 하는 일

- 잘린 속도를 담은 패킷이 나가면(ProtocolLib · 묶음 패킷 안 포함), 그 투사체의 **진짜 위치 · 속도**를 채널 `projectile_sync:motion` 으로 다시 보낸다.
- 보내는 때는 **같은 틱 끝**이다. 바닐라 패킷보다 늘 뒤에, 거의 같은 때 도착한다.
- **바닐라 패킷은 그대로 둔다.** 모드가 없는 클라이언트에는 아무것도 보내지 않는다 — 접속 · 화면이 지금과 같다.
- 대상은 투사체(`Projectile`)뿐이다. 서버의 판정 · 궤도는 바뀌지 않는다.

## 설정

`plugins/ProjectileSync/config.yml`

| 키 | 기본 | 뜻 |
|---|---|---|
| `debug` | `false` | 켜면 보낼 때마다 서버 콘솔에 한 줄 |

처음 잡을 때 «어느 길(낱개 · 묶음) · 어느 스레드» 를 콘솔에 한 번씩 남긴다.

## 본문 꼴

`byte 판(1)` · `int 엔티티 id` · `double x y z` · `double vx vy vz` — 53 바이트 · 빅엔디언.

## 빌드

JDK 21.

```bash
# ProtocolLib 5.4.0 jar 를 로컬 Maven 에 설치(install-file)한 뒤
./mvnw package
# → target/projectilesync-0.1.0.jar
```

## 라이선스

MIT (`LICENSE`).
