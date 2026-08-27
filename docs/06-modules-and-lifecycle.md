# Modules and lifecycle

## Manifest schema

`better-economy-module.yml` identifies the plugin as a Platform module:

```yaml
namespace: example
version: '1.0.0'

requires:
  core: '1.0.0'
  capabilities:
    - core:taxonomy-registry
    - core:account-directory
    - core:asset-registry
    - core:atomic-ledger

provides:
  capabilities:
    - example:rewards

taxonomies:
  - example:reward

metadata:
  vendor: Example Studio
```

| Field | Meaning |
|---|---|
| `namespace` | Stable lower-case namespace owned by this plugin. Required. |
| `version` | Module version reported to Core. |
| `requires.core` | Minimum compatible Core API version. |
| `requires.capabilities` | Core capabilities required for readiness. |
| `provides.capabilities` | Capabilities exposed by the module. |
| `taxonomies` | Taxonomy keys declared by the module. |
| `metadata` | String metadata persisted with the module record. |

The manifest must be a resource at the root of the compiled plugin JAR, beside `plugin.yml`.

## Available Core capabilities in 1.0.0

```text
core:module-session
core:taxonomy-registry
core:party-directory
core:account-directory
core:asset-registry
core:asset-roles
core:atomic-ledger
core:multi-asset
core:delivery-versus-payment
core:supply-authority
core:lots
core:reservations
core:quote-registry
core:currency-supply
core:schema-migrations
```

## Session authority

`PlatformService.connect(plugin)` returns a runtime `ModuleSession` tied to the real Bukkit plugin instance and its manifest namespace.

- Sessions cannot be constructed or forged by another plugin.
- A module may define operation types and registry entries only in its own namespace.
- A module may update only parties and accounts that it owns or operates.
- A module may publish quotes only under its own provider namespace.
- Supply authority cannot be self-granted.

Never pass a session to another plugin or persist its UUID. Reconnect after every plugin enable.

## Namespace collisions

A namespace is persistent. If `example` is already owned by plugin `ExampleEconomy`, a different plugin name cannot connect as `example`. Core rejects the collision rather than assigning ownership unpredictably.

Choose a stable namespace before publishing. Renaming the Java project or display name does not require changing the namespace.

## Readiness

A module becomes `READY` when:

- Core is `READY`;
- `requires.core` is compatible;
- all required Core capabilities exist;
- the manifest is valid.

Missing capabilities or an incompatible Core version produce a `DEGRADED` module session. A degraded session may be inspected but cannot mutate registries or submit ledger operations.

## Disable and reload

When a module is disabled, Core suspends its session. Definitions, assets, positions and history remain persisted. Disabling a module does not delete shared financial facts.

Calling `platform.disconnect(this)` in `onDisable()` is safe and explicit. Core also observes plugin lifecycle events.

## Version checks

Use the API constant rather than hard-coding a second value:

```java
if (!PlatformService.API_VERSION.equals(platform.apiVersion())) {
    getLogger().warning("Built for API " + PlatformService.API_VERSION
            + ", running " + platform.apiVersion());
}
```

`requires.core` is the authoritative minimum compatibility declaration.

