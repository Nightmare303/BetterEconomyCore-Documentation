# Installation and economy modes

## Requirements

- Paper 1.21.6 or newer
- Java 21
- A new BetterEconomy Core data folder for the first public `1.0.0` release
- Vault or VaultUnlocked only when another plugin requires Vault integration
- An external Vault economy provider when using `BRIDGE`

Pre-release databases and configuration files are not supported. Remove the old development data folder before testing `1.0.0`.

## Clean installation

1. Stop the server.
2. Place `BetterEconomyCore-1.0.0.jar` in `plugins/`.
3. Ensure that no separate `bettereconomycore-api` or `bettereconomycore-testkit` JAR is present in `plugins/`.
4. Start the server once.
5. Open `plugins/BetterEconomyCore/config.yml` and choose the economy mode and storage provider.
6. Restart the server after changing storage or economy mode.
7. Run `/eco platform status` and confirm that the Platform state is `READY`.

## STANDALONE

`STANDALONE` is the default and recommended mode for a new network.

- Core owns the base-currency ledger.
- Core registers itself as the Vault economy provider.
- Platform ledger operations, multi-asset positions, reservations and lots are available.
- SQLite and MySQL storage are supported.

```yaml
economy-mode: STANDALONE
```

## BRIDGE

`BRIDGE` delegates the base currency to an existing Vault economy provider.

- Core keeps its registries and module platform.
- Simple player operations exposed through the compatibility economy facade can use the external provider.
- The Platform atomic ledger rejects operations with `BRIDGE_UNSUPPORTED` because a generic Vault provider cannot guarantee an equivalent atomic and idempotent commit.
- Synthetic institutional accounts, multi-asset settlement and delivery-versus-payment must not be assumed available.

```yaml
economy-mode: BRIDGE
bridge:
  provider: auto
```

Set `bridge.provider` to `auto` to select an available provider, or to the exact provider plugin name to require it.

## Changing mode

Changing between `STANDALONE` and `BRIDGE` can make balances from the previous backend unavailable. Core blocks an unacknowledged mode change.

To acknowledge one intentional change:

```yaml
bridge:
  acknowledge-mode-switch-risk: true
```

Core resets this flag to `false` after startup. Always stop the server and back up the data folder before changing mode.

## Installing satellite plugins

Satellite plugins are installed beside Core:

```text
plugins/
├── BetterEconomyCore-1.0.0.jar
├── BetterEconomyBanking-2.0.0.jar
└── OtherBetterEconomyModule.jar
```

The API is already included in the runtime Core JAR. Never install the API JAR separately.

