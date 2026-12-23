# Changelog

All notable changes to Healing Reimagined will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html). Version-only suffixes (like `-1.21.1`) are the Minecraft
version on the jar file, not part of the semver version.

## [Unreleased]

### Changed

- Rebalanced all vanilla food and drink nourishment values: HP and healing duration now differ per item instead of
  matching vanilla nutrition, with fast snacks, slow hearty meals and percent-of-max-HP items (golden carrot `+50%`,
  golden apple `+66%`, enchanted golden apple `100%` over 2 s).

### Documentation

- Standardized `README.md` and `CHANGELOG.md` to the workspace documentation format.
- Added the CurseForge badge to `README.md` ahead of project approval.

## [1.0.0] - 2026-12-20

### Added

- Initial release.
- Replaced hunger with configurable nourishment: food and drinks restore or drain HP instantly or
  gradually, in flat HP or as a percentage of max health.
- Added `healingreimagined:health` effect with `amount`, `mode`, `duration`, `interval`, `lethal`,
  `damage_type` and `color` options.
- Added server config to disable hunger (`disableHunger`, on by default), convert food from other mods,
  and set HP/ticks per vanilla nutrition point.
- Added client config for hiding the food bar, coloured popups above the hotbar and item tooltips.
- Added a data map (`data/<namespace>/data_maps/item/nourishment.json`) with default values for every
  vanilla food and drink item; golden apple heals 20% of max HP and enchanted golden apple heals 100%.
- Added an API for other mods: `Nourishment`, `NourishmentEffect`, `NourishmentEffectType`,
  `NourishmentProvider`, `NourishmentItem`, `NourishmentDrinkItem`, `NourishmentApi`,
  `NourishmentConsumeEvent`, and a registry for custom effect types.
- Added testing commands `/healingreimagined sethealth <hp> [target]` and `/sethp <hp> [target]`.
- Added English and Russian translations.
