# Changelog

## Version 1.18.2 - 1.5.0

- config system parsing now based on vanilla codecs
- removed command `/healthcommand config show`
- changed command `/health get <targets>`
    - function returns the health of the target, if only one is selected
    - function returns the number of selected targets, if more than one is selected
- changed command syntax to `/health set <targets> <newHealth> [updateMaxHealth]` and
  `/health add <targets> <amount> [expandMaxHealth]`
    - `/health add` defaults to `expandMaxHealth=false`
        - `amount` may be positive or negative
        - health is clamped to `[0, max_health]` by default
        - with `expandMaxHealth=true`, maximum health is increased only when the resulting health would exceed
          `max_health`
    - `/health set` defaults to `updateMaxHealth=false`
        - `newHealth` must be positive
        - health is clamped to `[0, max_health]` when `updateMaxHealth=false`
        - with `updateMaxHealth=true`, maximum health becomes exactly `newHealth` and entity health becomes exactly
          `newHealth`
- added new config option `fireLivingHealEvent`
    - when using `/health add` and an entity's health increases, determines whether `LivingHealEvent` is fired
- removed config options `goBeyondMaxHealthForAdding` and `goBeyondMaxHealthForSetting` because they are replaced by the
  command arguments

## Version 1.18.2 - 1.4.2

- update `icon.png`
- fix modname in `fabric.mod.json`

## Version 1.18.2 - 1.4.1

- add ModMenu support
- remove translation files
    - now displays proper messages when only installed on the server

## Version 1.18.2 - 1.3

- port to 1.18.2
- move config to json format to have the same config on forge and fabric
- add command `/healthcommand`
    - `/healthcommand github` shows the url to the github page
    - `/healthcommand discord` shows the url to the discord server
    - `/healthcommand issues` shows the url to the issues page
    - `/healthcommand curseforge` shows the url to the curseforge page
    - `/healthcommand modrinth` shows the url to the modrinth page
    - `/healthcommand config`
        - `/healthcommand config reload` reloads the config
        - `/healthcommand config show` shows the config
        - `/healthcommand config reset` resets the config to its default values

## Version 1.18.1 - 1.2

- port to 1.18.1

## Version 1.17.1 - 1.2

- move config file to normal forge-config-folder

## Version 1.17.1 - 1.1

- added new subcommand `/health reset <targets>`
    - will reset the maximum health of the entity to the previous base value
    - `/health set <targets> <amount>` will now reduce the maximum health of the targets to the set amount

## Version 1.17.1 - 1.0

- added `/health` command
