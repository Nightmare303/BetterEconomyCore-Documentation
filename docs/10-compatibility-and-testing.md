# Compatibility facade and testing

## Platform API versus EconomyService

`PlatformService` is the authoritative API for BetterEconomy modules and new institutional integrations.

`EconomyService` remains a supported compatibility facade for:

- simple player-account reads;
- Vault-compatible deposits, withdrawals and transfers;
- payment toggles;
- balance leaderboards and history;
- integrations that do not need Platform registry ownership or multi-asset atomic settlement.

New modules should not define assets through the legacy `AssetRegistry`. Registry mutations belong to `PlatformService.assets()` and require a `ModuleSession`.

## Obtaining EconomyService

```java
RegisteredServiceProvider<EconomyService> registration =
        getServer().getServicesManager().getRegistration(EconomyService.class);

if (registration == null || !registration.getProvider().isReady()) {
    return;
}

EconomyService economy = registration.getProvider();
```

## Typed endpoints

When using the facade for institutional accounts, use typed overloads so Core validates or provisions the expected account type:

```java
economy.transferIdempotent(
        senderId,
        AccountType.PLAYER,
        receiverId,
        AccountType.COMPANY,
        "core:currency",
        5_000L,
        "Example purchase",
        "example:purchase:1842"
);
```

An existing account with another type returns `ACCOUNT_TYPE_MISMATCH`. In `BRIDGE`, account types unsupported by the external provider fail closed.

## Choosing the correct API

| Requirement | Use |
|---|---|
| Read or pay a player through a Vault-style economy | `EconomyService` |
| Register parties, institutional accounts or aliases | `PlatformService` |
| Register assets, roles or taxonomies | `PlatformService` |
| Multi-leg or multi-asset atomic settlement | `LedgerService` |
| Issue or retire tracked supply | `LedgerService` with Core-granted authority |
| Publish expiring market data | `QuoteRegistry` |
| Replace the self-balance interface | `BalanceViewProvider` |

## Testkit

The optional testkit is a developer dependency:

```xml
<dependency>
    <groupId>net.bettereconomy.core</groupId>
    <artifactId>bettereconomycore-testkit</artifactId>
    <version>1.0.0</version>
    <scope>test</scope>
</dependency>
```

It currently supplies shared ledger assertions:

```java
LedgerContractAssertions.requireSuccess(result);
LedgerContractAssertions.requireIdempotencyConflict(conflict);
```

Never install the testkit on a production server.

## Recommended contract tests

Every module that moves value should test:

- same idempotency key and same request returns one commit;
- same key and different request returns `IDEMPOTENCY_CONFLICT`;
- insufficient position produces no partial effects;
- inactive account or asset is rejected;
- restart between submit and domain finalisation is recoverable;
- compensation is a new linked operation;
- `BRIDGE_UNSUPPORTED` happens before Platform movement;
- callbacks do not perform unsafe Bukkit work from worker threads.

## Compatibility policy

Use `PlatformService.API_VERSION` at compile time and declare `requires.core` in the module manifest. Treat additive API changes as compatible only when documented for the relevant release. Do not import implementation packages or use reflection to reach Core internals.

