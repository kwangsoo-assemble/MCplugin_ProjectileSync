# ProjectileSync — 빠른 투사체의 진짜 위치 · 속도 보내기 (Purpur 1.21.8 · 서버 플러그인)

바닐라 1.21.8 은 엔티티 속도를 축마다 ±3.9 블록/틱으로 잘라 보낸다. 이 플러그인은 잘린 패킷이 나간 투사체의 진짜 위치 · 속도를 채널 `projectile_sync:motion` 으로 다시 보낸다. 받는 쪽은 클라 모드 `mc_repositories/mods/projectile_sync`.

- **짝** — 클라 모드와 본문 바이트가 같아야 한다(판 1 · 53 바이트). 계약 검사: 하네스 `projects/mc_repositories/tests/projectile_sync/verify_golden.py`(두 저장소 시험의 `GOLDEN` == `golden.txt`).
- **바닐라 패킷은 그대로** — 모드 없는 클라는 지금과 같다. 채널을 등록한 클라에만 보낸다.
- **스레드** — 리스너는 패킷 값만 읽어 큐에 넣고, 엔티티는 다음 틱 시작 메인 스레드에서 읽는다. 묶음 패킷(`BUNDLE`)도 듣는다.
- **설정** — `config.yml` `debug`(보낼 때마다 콘솔 한 줄). 처음 잡을 때 «어느 길 · 어느 스레드» 두 줄은 늘 남는다.
- 의존: ProtocolLib 5.4.0 — 서버 jar 를 로컬 설치해 쓴다(SilentSteps 와 같다).
- 빌드: `JAVA_HOME` = JDK 21 · `.\mvnw.cmd package` → `target/projectilesync-<버전>.jar`
- 설계 · 기록: 하네스 `projects/mc_repositories/design/투사체_속도_동기화/plan.md` · `progress.md` M72.
