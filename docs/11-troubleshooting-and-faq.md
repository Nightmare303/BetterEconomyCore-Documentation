# Troubleshooting and FAQ

## Core disables itself during startup

Check the console immediately above the disable message.

Common causes:

- database connection failure;
- unsupported `economy-mode` value;
- unacknowledged switch between `STANDALONE` and `BRIDGE`;
- invalid or incomplete bundled message catalogue;
- incompatible Java or Paper version.

## A module cannot connect

Confirm that:

- `BetterEconomyCore` is listed in the module's `depend` section;
- `better-economy-module.yml` is present at the root of the module JAR;
- the namespace is valid and not owned by another plugin;
- `requires.core` is compatible with `1.0.0`;
- every required capability is available.

Use `/eco module list` and `/eco module info <namespace>` to inspect state.

## Why is my module DEGRADED?

Core marks a module degraded when its minimum Core version is not satisfied, required capabilities are missing, or the Platform itself is not ready. A degraded session cannot mutate shared state.

## Why does the ledger return BRIDGE_UNSUPPORTED?

Core `1.0.0` cannot guarantee an atomic and idempotent Platform commit through a generic Vault economy. Use `STANDALONE` for Platform ledger operations. Simple player operations may use the `EconomyService` bridge facade.

## Why does an asset resolve as AMBIGUOUS or fail registration?

Asset IDs, names, codes, symbols and aliases are globally exact and case-insensitive. Choose another identifier. Core never resolves a collision randomly.

## Why is an endpoint alias invisible?

`AUTHORIZED` and `HIDDEN` aliases require the appropriate permission or the owning module session. Another module cannot inspect private aliases owned by a different namespace.

## Why does issue or retire return UNAUTHORIZED?

An `ISSUABLE` asset is not enough. Core must grant supply authority for the exact module namespace, asset or role, and operation type. Modules cannot grant this authority to themselves.

## Why did an idempotency conflict occur?

The same idempotency key or operation UUID was used for different canonical effects. Reuse a key only when retrying the same logical action. Generate a new key for a different business action.

## Should API, Javadocs or testkit JARs be installed on the server?

No. Install only `BetterEconomyCore-1.0.0.jar`. API classes are already included in that runtime JAR.

## Is Core open source?

No. The implementation is proprietary. Developers receive the binary API SDK, Javadocs and examples required to build independent plugins against the supported public contracts.

## Where is the database?

SQLite uses `plugins/BetterEconomyCore/database.db`. MySQL uses the configured database. Stop the server and create a backup before maintenance. Never edit positions or operation tables manually.

## Where should I report a problem?

@NightmareSupportBot on Telegram.
Include:

- Core version;
- Paper build and Java version;
- `STANDALONE` or `BRIDGE` mode;
- storage provider;
- relevant module versions;
- the complete error and surrounding console lines;
- exact reproduction steps.

Remove passwords, connection strings and private player data before posting logs.

