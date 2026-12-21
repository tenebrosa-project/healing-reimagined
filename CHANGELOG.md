# Changelog

## 1.0.0 — 2026-12-20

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
