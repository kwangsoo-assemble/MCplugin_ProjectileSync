# MCplugin_ProjectileSync

A server plugin that fixes fast projectiles appearing to curve on the client, for Paper and Purpur 1.21.8.
Use it together with the client mod [MCmod_ProjectileSync](https://github.com/kwangsoo-assemble/MCmod_ProjectileSync).
Made with AI tools.

## At a glance

| Item | Value |
|---|---|
| Version | `0.1.0` |
| Requires | Paper or Purpur 1.21.8, ProtocolLib `5.4.0` |
| Pair | Client mod MCmod_ProjectileSync `0.1.0` (payload version 1) |
| Java | 21 |

Downloads are on the [Releases](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/releases) page.

## What it does

- Sends the true position and velocity of fast projectiles on the channel `projectile_sync:motion`.
- Sends them at the end of the same tick, right after the vanilla packet.
- Leaves vanilla packets untouched, so clients without the mod see no change.
- Handles only projectiles, so server-side hits and trajectories do not change.

## More

The [wiki](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/wiki) has the details.

- [How it works](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/wiki/How-it-works): why arrows curve, what the plugin sends, and the payload
- [Configuration](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/wiki/Configuration)
- [Building](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/wiki/Building)
- [History](https://github.com/kwangsoo-assemble/MCplugin_ProjectileSync/wiki/History)

## License

MIT (`LICENSE`).
