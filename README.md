# BetterEconomy Core Documentation

BetterEconomy Core is the shared runtime and authoritative economy platform for the BetterEconomy ecosystem. It keeps modules interoperable by providing common identities, taxonomies, accounts, assets, positions, supply tracking, quotes and an atomic ledger.

Core is intentionally infrastructure-focused. Satellite plugins such as BetterEconomy Banking provide specialised economic features, while Core ensures that every module uses the same definitions and financial state.

## Current release

- BetterEconomy Core: `1.0.0`
- Platform API: `1.0.0`
- Java: `21`
- Server: Paper `1.21.6` or newer
- Storage: SQLite or MySQL
- Economy modes: `STANDALONE` and `BRIDGE`

Only `BetterEconomyCore-1.0.0.jar` is installed on the server. The API and testkit JARs are development dependencies and must not be placed in the server's `plugins` directory.

## Documentation

### Server owners and administrators

- [Installation and economy modes](docs/01-installation.md)
- [Configuration and messages](docs/02-configuration.md)
- [Commands and permissions](docs/03-commands-and-permissions.md)
- [Concepts and architecture](docs/04-concepts-and-architecture.md)
- [Troubleshooting and FAQ](docs/11-troubleshooting-and-faq.md)

### Plugin developers

- [API getting started](docs/05-api-getting-started.md)
- [Module manifest and lifecycle](docs/06-modules-and-lifecycle.md)
- [Registries, parties, accounts and assets](docs/07-registries.md)
- [Atomic ledger](docs/08-ledger.md)
- [Quotes, events and extension points](docs/09-quotes-events-and-extensions.md)
- [Compatibility facade and testkit](docs/10-compatibility-and-testing.md)
- [Basic example module](examples/basic-module/README.md)

## Runtime and SDK downloads

| File | Audience | Install on server |
|---|---|---:|
| `BetterEconomyCore-1.0.0.jar` | Server owners | Yes |
| `bettereconomycore-api-1.0.0.jar` | Developers | No |
| `bettereconomycore-api-1.0.0-javadoc.jar` | Developers | No |
| `bettereconomycore-testkit-1.0.0.jar` | Developers writing tests | No |

## Source and licensing notice

BetterEconomy Core is distributed as proprietary software. This documentation describes the public API only and does not expose or grant access to the Core implementation. API use is subject to the developer terms supplied with the SDK. See [Legal notice](LEGAL.md).

