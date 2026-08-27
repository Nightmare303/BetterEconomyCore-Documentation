# Concepts and architecture

## Core and satellite modules

Core owns facts that must be shared across plugins. Satellite modules own their domain rules.

```text
BetterEconomy Core
├── module sessions and capabilities
├── shared taxonomies
├── parties and accounts
├── assets, aliases and roles
├── positions, supply, lots and reservations
├── atomic operations
└── published quotes

Satellite modules
├── Banking rules
├── Corporate rules
├── investment products
└── other specialised domains
```

Core does not decide what a loan, bond coupon, company strategy or tax rule means. A module calculates those domain outcomes and asks Core to persist the shared financial effects.

## Registry keys

Shared definitions use a stable `namespace:path` identifier:

```text
core:currency
banking:settlement
example:reward_transfer
```

Keys are lower-case and case-insensitive at parsing time. Namespace and path may contain letters, digits, `.`, `_`, `/` and `-`, and must begin with a letter or digit.

Each module can create or modify only definitions in its own namespace. Core administration can inspect all namespaces.

## Party, account and asset

- A **Party** is the beneficial economic identity: player, company, organisation, state, AI or system.
- An **Account** is an operational container: payment, treasury, custody, escrow, restricted or module-specific account.
- An **Asset** is what the account holds: money, commodity, equity, debt security, fund, crypto-asset, derivative or another instrument.

One party may have multiple accounts. One account may hold multiple assets.

## Positions and supply

A position is the quantity of one asset held by one account. Supply is the financialised quantity issued minus the quantity retired.

For each asset in an operation:

```text
sum(position deltas) = supply delta
```

A transfer has a zero supply delta. An issue has a positive supply delta. A retirement has a negative supply delta.

Currency supply is not called M1 or M2. Satellite modules may calculate macroeconomic aggregates separately, including claims not yet monetised.

Commodity supply is financialised custody supply and is not automatically currency creation.

## Atomicity and idempotency

A Platform ledger request commits all its effects in one database transaction or none of them. Every request has both an operation UUID and a caller-stable idempotency key.

- Same key and same canonical request: Core returns the previous result.
- Same key and different request: `IDEMPOTENCY_CONFLICT`.
- No fallback to partial multi-step settlement is performed.

## Revisions

Taxonomy, party, account, asset and role changes increment persistent revisions. Consumers should use revisions to invalidate cached snapshots instead of holding registry data forever.

## Readiness

Platform and module states are:

- `STARTING`
- `READY`
- `DEGRADED`
- `SUSPENDED`
- `FAILED`

Only a `READY` module session can mutate Platform state or submit ledger operations.

