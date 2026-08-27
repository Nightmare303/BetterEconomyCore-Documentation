# Registries, parties, accounts and assets

## Taxonomy registry

Taxonomies provide shared namespaced definitions and optional parent relationships.

```java
RegistryKey rewardType = RegistryKey.parse("example:reward");

TaxonomyDefinition definition = new TaxonomyDefinition(
        rewardType,
        session.namespace(),
        null,
        Set.of(),
        Map.of("description", "Example reward category"),
        0L
);

TaxonomyDefinition persisted = platform.taxonomies().register(session, definition);
```

A module can register only keys in its own namespace. Re-registering an owned definition updates it and produces a new revision.

## Parties

A party represents beneficial ownership independently from the account that stores a position.

```java
UUID partyId = UUID.randomUUID();

PartyDefinition party = platform.parties().register(session, new PartyDefinition(
        partyId,
        session.namespace(),
        RegistryKey.parse("core:organization"),
        "Example Organisation",
        PartyStatus.ACTIVE,
        Map.of(),
        0L
));
```

Party states are `ACTIVE`, `SUSPENDED` and `CLOSED`. Party UUID collisions across namespaces are rejected.

## Accounts

An account requires an existing beneficial owner party.

```java
UUID accountId = UUID.randomUUID();

AccountDefinition account = platform.accounts().register(session, new AccountDefinition(
        accountId,
        party.partyId(),
        session.namespace(),
        RegistryKey.parse("core:treasury"),
        AccountStatus.ACTIVE,
        Set.of(),
        AccountVisibility.AUTHORIZED,
        Map.of("purpose", "rewards"),
        0L
));
```

Account states are `PENDING`, `ACTIVE`, `BLOCKED`, `FROZEN` and `CLOSED`. Ledger movements require an `ACTIVE` account.

### Endpoint aliases

Aliases are exact, persistent and case-insensitive:

```java
platform.accounts().registerAlias(session, new EndpointAlias(
        "Example Treasury",
        account.accountId(),
        AccountVisibility.AUTHORIZED,
        "example.treasury.use",
        session.namespace()
));
```

Visibility rules:

- `PUBLIC`: generally discoverable and resolvable;
- `AUTHORIZED`: requires the declared permission in permission-aware user interfaces;
- `HIDDEN`: omitted from unauthorised discovery and resolution.

An alias already mapped to the same account is idempotent. Mapping it to another account is a blocking collision.

## Assets

```java
RegistryKey tokenId = RegistryKey.parse("example:token");

AssetDefinition token = platform.assets().register(session, new AssetDefinition(
        tokenId,
        session.namespace(),
        null,
        AssetClass.OTHER,
        "Example Token",
        "EXT",
        "◆",
        0,
        Set.of(AssetCapability.FUNGIBLE, AssetCapability.TRANSFERABLE),
        party.partyId(),
        SupplyPolicy.UNTRACKED,
        AssetStatus.ACTIVE,
        Map.of(),
        0L
));
```

Asset classes:

```text
MONEY, COMMODITY, EQUITY, DEBT_SECURITY, FUND,
CRYPTO_ASSET, DERIVATIVE, OTHER
```

Capabilities:

```text
FUNGIBLE, TRANSFERABLE, ISSUABLE, REDEEMABLE,
QUOTABLE, SETTLEMENT_CAPABLE, PHYSICAL, LOT_TRACKED
```

Supply policies:

```text
FIXED, AUTHORIZED, EXTERNAL_CUSTODY, UNTRACKED
```

The decimal scale ranges from 0 to 18. Monetary amounts are stored as `long` minimum units: with scale 2, `1050` means `10.50`.

Names, codes, symbols and aliases share a global exact namespace. Collisions across different assets are rejected atomically.

### Resolving human references

```java
AssetReferenceResult result = platform.assets().resolveExact("Example Token", false);

switch (result.status()) {
    case RESOLVED -> use(result.asset());
    case NOT_FOUND -> report("Unknown asset");
    case AMBIGUOUS -> report("Ambiguous asset reference");
    case INACTIVE -> report("Asset is not active");
}
```

`suggestions()` returns active names, codes and aliases. Technical IDs remain available but are not intended as the only user input.

## Asset roles

Roles let modules refer to a purpose instead of caching one asset ID:

```java
RegistryKey role = RegistryKey.parse("example:settlement");
platform.assets().setRole(session, role, token.id());

Optional<AssetRoleAssignment> current = platform.assets().role(role);
```

A module owns roles in its own namespace. The built-in `core:default` role identifies the default Core asset. `banking:settlement` requires an active, settlement-capable asset with scale 2.

Use registry revisions to invalidate cached asset or role snapshots.

