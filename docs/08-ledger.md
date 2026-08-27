# Atomic ledger

The Platform ledger is the authoritative mutation boundary for positions, supply, reservations and identified lots.

## Required request fields

Every `LedgerOperationRequest` requires:

- a unique operation UUID;
- a caller-stable idempotency key;
- the module session;
- an operation type;
- at least one position, reservation or lot effect.

Actor, correlation UUID, compensation link and metadata are optional but recommended for auditability.

## Transfer example

```java
RegistryKey assetId = RegistryKey.parse("core:currency");
RegistryKey operationType = RegistryKey.parse("example:reward_transfer");
long amount = 2_500L; // 25.00 for a scale-2 asset

LedgerOperationRequest request = LedgerOperationRequest
        .builder(session, operationType, "example:reward:order-1842")
        .actor(actorPartyId)
        .correlation(correlationId)
        .leg(sourceAccountId, assetId, -amount)
        .leg(destinationAccountId, assetId, amount)
        .metadata("reason", "Reward payout")
        .build();

platform.ledger().submit(request).thenAccept(result -> {
    if (result.committed()) {
        getLogger().info("Committed operation " + result.operationId());
    } else {
        getLogger().warning("Rejected: " + result.code()
                + " / " + result.errorMessage().orElse("no detail"));
    }
});
```

The operation type must be `core:*` or owned by the calling module session. Ordinary modules should use their own namespace.

## Idempotency

An idempotency key identifies one logical business action, not one attempt. Derive it from a stable contract, order, workflow or command identifier.

Good:

```text
example:reward:order-1842
example:refund:invoice-91
```

Bad:

```text
example:reward:<new-random-uuid-on-every-retry>
```

Core stores a canonical fingerprint. Replaying the same key and same request returns the previous result. Reusing the key with different effects returns `IDEMPOTENCY_CONFLICT`.

## Issue and retire

Issuing an asset requires matching positive position and supply deltas:

```java
.leg(destinationAccountId, assetId, amount)
.supply(assetId, amount)
```

Retiring requires matching negative deltas:

```java
.leg(sourceAccountId, assetId, -amount)
.supply(assetId, -amount)
```

A module cannot grant itself supply authority. Core must authorise the exact module namespace, asset or role, and operation type. Without a matching grant, the result is `UNAUTHORIZED`.

Supply authority also classifies whether an issue or retirement contributes to currency money-creation metrics. Commodity custody operations can change financialised commodity supply while remaining non-monetary.

## Reservations

Reservations reduce spendable capacity without immediately transferring the position.

```java
new ReservationInstruction(
        ReservationInstruction.Action.RESERVE,
        "example:order:1842",
        sourceAccountId,
        assetId,
        amount
)
```

Actions are:

- `RESERVE`: create an idempotent hold;
- `RELEASE`: close the hold without transferring it;
- `SETTLE`: close the hold and transfer its value to a receiver account.

Settlement and its generated position effects occur in the same Core commit.

## Lots

Assets with `LOT_TRACKED` require lot instructions that exactly match their position and supply effects.

Lot actions:

- `ISSUE`
- `TRANSFER`
- `RETIRE`
- `CHANGE_CUSTODY`

A lot records its asset, current account, quantity, custody state, status, version and last operation UUID. Core exposes both current lots and immutable lot effects for an operation.

## Delivery-versus-payment

A single request may contain multiple assets. For example, a security purchase can debit currency from the buyer, credit the seller, and transfer the security lot from seller to buyer in one commit.

All legs, supply effects, reservations and lot movements succeed together or none are persisted.

## Compensation

After a Core commit, do not rewrite balances to simulate a rollback. Submit a new idempotent operation with:

```java
.compensates(originalOperationId)
```

Use a new deterministic operation UUID, a new idempotency key and a specific compensating operation type. The original operation must already be committed.

## Policies

`OperationPolicy` is a synchronous, side-effect-free pre-commit check executed on a Core worker thread.

```java
OperationPolicy policy = request -> {
    if (maintenanceMode) {
        return OperationPolicyDecision.reject(
                LedgerResultCode.NOT_READY,
                "Example module is in maintenance mode"
        );
    }
    return OperationPolicyDecision.allow();
};

platform.ledger().registerPolicy(session, policy);
```

Unregister the same policy instance during module shutdown. Never perform Bukkit world work, blocking network calls or ledger mutations from a policy.

## Result codes

| Code | Meaning |
|---|---|
| `SUCCESS` | The operation committed. |
| `NOT_READY` | Platform or module session is not ready. |
| `UNKNOWN_ACCOUNT` | A referenced account does not exist. |
| `UNKNOWN_ASSET` | A referenced asset does not exist. |
| `ACCOUNT_BLOCKED` | A referenced account is not active. |
| `INSUFFICIENT_POSITION` | Available position is too small after reservations. |
| `UNAUTHORIZED` | Namespace ownership or supply authority is missing. |
| `IDEMPOTENCY_CONFLICT` | The key or operation UUID was previously used differently. |
| `STALE_MARKET_DATA` | A required quote is no longer current. |
| `CAPABILITY_UNAVAILABLE` | The asset lacks a required capability or is inactive. |
| `BRIDGE_UNSUPPORTED` | The configured bridge cannot guarantee the requested atomic operation. |
| `TRANSIENT_FAILURE` | A retryable infrastructure or database failure occurred. |
| `FAILED` | Validation or an unrecoverable operation failure occurred. |

Check both `result.committed()` and `result.code()`. Do not infer success from a completed future alone.

## BRIDGE limitation

In Core `1.0.0`, generic Platform ledger submissions are rejected in `BRIDGE` mode before any Platform movement. Generic Vault providers do not expose a durable idempotency and atomic multi-asset contract. Use `STANDALONE` for Platform ledger features.

