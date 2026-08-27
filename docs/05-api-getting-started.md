# API getting started

## SDK contents

Developers need the binary SDK, not the Core implementation:

```text
bettereconomycore-api-1.0.0.jar
bettereconomycore-api-1.0.0-javadoc.jar
```

Do not add either file to the server. `BetterEconomyCore-1.0.0.jar` already contains the API at runtime.

## Install the downloaded API into Maven locally

Run this once from the directory containing the API JAR:

```shell
mvn install:install-file \
  -Dfile=bettereconomycore-api-1.0.0.jar \
  -DgroupId=net.bettereconomy.core \
  -DartifactId=bettereconomycore-api \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

Then use a provided dependency:

```xml
<dependency>
    <groupId>net.bettereconomy.core</groupId>
    <artifactId>bettereconomycore-api</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

`provided` is essential: a satellite plugin must not shade or bundle a second copy of the Core API.

## Gradle without a Maven repository

Place the downloaded API JAR in the developer project's `libs/` directory:

```kotlin
dependencies {
    compileOnly(files("libs/bettereconomycore-api-1.0.0.jar"))
}
```

## plugin.yml

An integration that cannot run without Core must declare a hard dependency:

```yaml
name: ExampleEconomyModule
version: '1.0.0'
main: com.example.economy.ExampleModulePlugin
api-version: '1.21'
depend:
  - BetterEconomyCore
```

Use `softdepend` only when the plugin is fully functional without Core and guards every API access.

## Module manifest

Every plugin calling `PlatformService.connect(plugin)` must include `better-economy-module.yml` in the root of its JAR. See [Module manifest and lifecycle](06-modules-and-lifecycle.md).

## Obtaining PlatformService

Core publishes the API through Bukkit's service manager:

```java
RegisteredServiceProvider<PlatformService> registration =
        getServer().getServicesManager().getRegistration(PlatformService.class);

if (registration == null) {
    getLogger().severe("BetterEconomy Core Platform API is unavailable.");
    getServer().getPluginManager().disablePlugin(this);
    return;
}

PlatformService platform = registration.getProvider();
ModuleSession session = platform.connect(this);

if (platform.state() != PlatformState.READY
        || session.state() != PlatformState.READY) {
    getLogger().severe("BetterEconomy Platform or this module is not READY.");
    getServer().getPluginManager().disablePlugin(this);
}
```

Do not cast the provider to a Core implementation class. Only import types from `net.bettereconomy.core.api`.

## Service map

```java
platform.taxonomies(); // shared type definitions
platform.parties();    // beneficial identities
platform.accounts();   // operational accounts and aliases
platform.assets();     // assets, aliases and roles
platform.ledger();     // positions, supply, operations, reservations and lots
platform.quotes();     // module-published market data
```

## Asynchronous operations

Ledger queries and submissions return `CompletableFuture`. Their callbacks are not guaranteed to run on the Bukkit primary thread.

```java
platform.ledger().position(accountId, assetId)
        .thenAccept(position -> getLogger().info("Position: " + position))
        .exceptionally(error -> {
            getLogger().severe("Position query failed: " + error.getMessage());
            return null;
        });
```

Logging and pure calculations are safe in the callback. Schedule inventory, entity, world or other thread-bound Bukkit work through the appropriate server scheduler.

## Complete example

The [basic module example](../examples/basic-module/README.md) connects to Core, validates readiness and registers a namespaced taxonomy definition.

