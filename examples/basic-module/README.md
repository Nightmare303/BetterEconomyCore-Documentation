# Basic module example

This example demonstrates the minimum safe Platform integration:

- declares a hard dependency on BetterEconomy Core;
- supplies `better-economy-module.yml`;
- obtains `PlatformService` from Bukkit's service manager;
- creates a namespace-bound `ModuleSession`;
- validates Platform and module readiness;
- registers one owned taxonomy definition;
- disconnects cleanly.

## Prepare the API dependency

Download `bettereconomycore-api-1.0.0.jar`, then install it into the local Maven repository:

```shell
mvn install:install-file \
  -Dfile=bettereconomycore-api-1.0.0.jar \
  -DgroupId=net.bettereconomy.core \
  -DartifactId=bettereconomycore-api \
  -Dversion=1.0.0 \
  -Dpackaging=jar
```

## Build

```shell
mvn clean package
```

Copy only the resulting example plugin JAR to a test server that already contains `BetterEconomyCore-1.0.0.jar`.

This example is documentation and does not grant access to the Core implementation.

