# Commands and permissions

Arguments in `<angle brackets>` are required. Arguments in `[square brackets]` are optional. Asset references are exact and case-insensitive; display names containing spaces are supported.

## Player commands

| Command | Description | Permission |
|---|---|---|
| `/balance [player] [asset]` | Opens the balance view or reads a selected balance. | `bettereconomycore.command.balance` |
| `/balancetop [asset]` | Displays the top ten balances for an asset. | `bettereconomycore.command.baltop` |
| `/pay <player> <amount> [asset]` | Transfers an asset to another player. | `bettereconomycore.command.pay` |
| `/paytoggle` | Enables or disables incoming payments. | `bettereconomycore.command.paytoggle` |
| `/ecohelp` | Opens the interactive command guide. | `bettereconomycore.command.help` |

Viewing another player's balance additionally requires `bettereconomycore.command.balance.others`.

Aliases include `/bal`, `/money`, `/baltop`, `/togglepay` and `/economyhelp`.

## Balance administration

| Command | Effect |
|---|---|
| `/eco give <player> <amount> [asset]` | Issues the selected amount to the player. |
| `/eco take <player> <amount> [asset]` | Retires the selected amount from the player. |
| `/eco set <player> <amount> [asset]` | Adjusts the player position to the exact requested balance. |

These commands require `bettereconomycore.command.admin`. Italian pre-release verbs are not supported.

## Platform inspection

| Command | Description |
|---|---|
| `/eco platform status` | Displays API version, Platform state and capabilities. |
| `/eco module list` | Lists connected modules. |
| `/eco module info <namespace>` | Inspects one connected module. |
| `/eco taxonomy list` | Lists shared taxonomy definitions. |
| `/eco taxonomy info <namespace:path>` | Inspects one taxonomy definition. |
| `/eco account resolve <alias|uuid>` | Resolves an exact endpoint reference. |
| `/eco account info <uuid>` | Inspects one account. |
| `/eco ledger operation <uuid>` | Displays a persisted ledger result. |

## Asset administration

Asset administration requires `bettereconomycore.command.asset.admin`.

| Command | Description |
|---|---|
| `/eco asset list` | Lists registered assets and aliases. |
| `/eco asset info <asset>` | Shows class, scale, supply policy, capabilities and revision. |
| `/eco asset default <asset>` | Assigns the `core:default` role. |
| `/eco asset alias add <alias> <asset>` | Adds an exact persistent alias. |
| `/eco asset alias remove <alias>` | Removes an alias owned by Core. |
| `/eco asset role list` | Lists asset role assignments. |
| `/eco asset role show <namespace:path>` | Shows one role assignment. |
| `/eco asset role set <namespace:path> <asset>` | Assigns a Core-owned role. |
| `/eco asset role unset <namespace:path>` | Removes a Core-owned role assignment. |
| `/eco asset supply <asset>` | Displays issued, retired, outstanding and on-ledger quantities. |

Names, codes, symbols and aliases are globally exact and case-insensitive. A collision with another asset is rejected instead of being resolved unpredictably.

## Permission defaults

| Permission | Default |
|---|---:|
| `bettereconomycore.command.balance` | Everyone |
| `bettereconomycore.command.balance.others` | Operators |
| `bettereconomycore.command.pay` | Everyone |
| `bettereconomycore.command.baltop` | Everyone |
| `bettereconomycore.command.paytoggle` | Everyone |
| `bettereconomycore.command.help` | Everyone |
| `bettereconomycore.command.admin` | Operators |
| `bettereconomycore.command.asset.admin` | Operators |

