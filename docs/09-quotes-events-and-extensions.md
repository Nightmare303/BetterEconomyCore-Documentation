# Quotes, events and extension points

## Publishing quotes

Core stores quotes supplied by modules. It never invents a missing price.

```java
Instant observedAt = Instant.now();

AssetQuote quote = new AssetQuote(
        UUID.randomUUID(),
        RegistryKey.parse("core:gold/ingot"),
        RegistryKey.parse("core:currency"),
        session.namespace(),
        new BigDecimal("72.50"),
        observedAt,
        observedAt.plus(Duration.ofMinutes(15)),
        Map.of("source", "example-provider")
);

platform.quotes().publish(session, quote);
```

Requirements:

- the provider namespace must equal the session namespace;
- quoted and quote assets must exist and be active;
- the quoted asset must have `QUOTABLE`;
- the price cannot be negative;
- expiry must be after observation time.

## Reading quotes

```java
Optional<AssetQuote> current = platform.quotes().latestFresh(
        RegistryKey.parse("core:gold/ingot"),
        RegistryKey.parse("core:currency"),
        Instant.now()
);
```

`latestFresh` never returns an expired quote. A consumer that requires current market data must fail or enter a degraded state when the result is empty; it must not silently substitute zero.

`history(asset, quoteAsset, limit)` returns newest observations first, including expired historical entries.

## Ledger events

| Event | Timing | Cancellable |
|---|---|---:|
| `LedgerOperationCommittedEvent` | Strictly after database commit | No |
| `LedgerOperationRejectedEvent` | After rejection or failure | No |

Both events are asynchronous and immutable. Never attempt to alter the committed operation from an event listener.

```java
@EventHandler
public void onLedgerCommit(LedgerOperationCommittedEvent event) {
    LedgerOperationResult result = event.result();
    getLogger().info("Committed " + result.operationId());
}
```

Schedule thread-bound Bukkit work before interacting with players, entities, inventories or worlds.

## Economy facade events

The simpler `EconomyService` facade exposes these Bukkit events:

| Event | Purpose |
|---|---|
| `EconomyServiceReadyEvent` | Economy facade became ready, including a late BRIDGE provider. |
| `EconomyPreTransactionEvent` | Cancellable check before a facade transaction. |
| `EconomyTransactionEvent` | Informational notification after a successful facade transaction. |
| `AssetRegisteredEvent` | Legacy asset facade registered an asset. |
| `AssetDeactivatedEvent` | Legacy asset facade deactivated an asset. |
| `AssetPriceChangeEvent` | Cancellable legacy price-change contract. |

Event constructors detect the calling thread. Always check `event.isAsynchronous()` when thread context matters.

## Balance view provider

A satellite plugin may replace the default self-balance GUI without duplicating the Core balance store:

```java
BalanceViewProvider provider = player -> {
    openCustomBalanceView(player);
    return true;
};

getServer().getServicesManager().register(
        BalanceViewProvider.class,
        provider,
        this,
        ServicePriority.Normal
);
```

Return `true` only when the provider opened or otherwise handled the view. Core falls back to its own balance GUI when no provider handles the request.

