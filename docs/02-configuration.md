# Configuration and messages

## Main configuration

```yaml
default-asset: "core:currency"
economy-mode: STANDALONE

bridge:
  provider: auto
  acknowledge-mode-switch-risk: false

storage:
  type: sqlite

  sqlite:
    file: database.db

  mysql:
    host: 127.0.0.1
    port: 3306
    database: bettereconomy
    username: root
    password: password
    useSSL: false
```

| Key | Description |
|---|---|
| `default-asset` | Exact asset ID, display name or alias used when a command omits the asset. It is normalised to the canonical asset. |
| `economy-mode` | `STANDALONE` or `BRIDGE`. |
| `bridge.provider` | `auto` or the exact external Vault provider name. |
| `bridge.acknowledge-mode-switch-risk` | One-start acknowledgement required when changing the stored economy mode. |
| `storage.type` | `sqlite` or `mysql`. |
| `storage.sqlite.file` | Reserved filename setting. Core `1.0.0` uses `database.db` inside its data folder. |
| `storage.mysql.*` | MySQL connection details. Core `1.0.0` uses SSL disabled; keep `useSSL: false`. |

Do not edit the database manually. Account positions, supply, operations and registry revisions must remain consistent.

## Message catalogue

Every player-facing Core message is stored in `messages.yml` and rendered with MiniMessage.

```yaml
catalog-version: 1
prefix: "<#3498db>[Core]</#3498db> "
```

Supported formatting includes named colours, HEX colours, gradients, bold text, hover text and click actions. Dynamic values use declared placeholders such as `<player>`, `<asset>` and `<amount>`.

Core validates the catalogue at startup:

- a missing or malformed custom entry falls back to the bundled English value;
- invalid MiniMessage syntax falls back safely;
- missing required placeholders make that custom entry invalid;
- an incomplete bundled catalogue is a fatal packaging error.

Keep `catalog-version: 1`. Do not add unrelated YAML leaves or remove required entries.

## Default assets

A clean installation registers:

| ID | Display name | Class | Scale |
|---|---|---|---:|
| `core:currency` | Currency | Money | 2 |
| `core:gold/block` | Gold Block | Commodity | 0 |
| `core:gold/ingot` | Gold Ingot | Commodity | 0 |
| `core:gold/raw` | Raw Gold | Commodity | 0 |

Asset IDs are stable technical identifiers. Commands accept exact display names and aliases, so players do not normally need to type IDs.

