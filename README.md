# Neontpa
Server-side teleport requests for Minecraft 1.21.1 and NeoForge 21.1.116 or newer. Install the mod on the server. Vanilla clients can use the chat buttons and action bar without a resource pack.

- `/tpa <player>` asks to teleport to that player.
- `/tpahere <player>` asks that player to teleport to you.
- Open chat and click <span style="color: #66FFE6; text-decoration: underline;">[Accept]</span> or <span style="color: #66FFE6; text-decoration: underline;">[Deny]</span> on an incoming request. The original `/tpaccept [player]`, `/tpdeny [player]`, and `/tpcancel [player]` commands also work.
- Both players see the result above the hotbar. An accepted request teleports after a configurable countdown (three seconds by default), including across dimensions by default. The destination is the target player's current dimension and position when the countdown ends. The countdown stops if either player disconnects or dies.

Configure the mod in the server-wide `<server_folder>/config/neotpa-common.toml`:

```toml
countdownSeconds = 3
allowCrossDimensions = true
```

Set `allowCrossDimensions = false` to require both players to be in the same dimension. When disabled, cross-dimension requests cannot be accepted, and an active countdown is cancelled if the players are in different dimensions. Restart the server after editing the config.
