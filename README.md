# Healing Reimagined

**NeoForge 1.21.1 · MIT License**

Healing Reimagined reworks Minecraft's survival loop: the hunger system is disabled, and food and drinks
restore (or drain) health **over time** instead of filling a hunger bar. Every value is configurable via
server/client configs and datapacks, and other mods can define their own eatable/drinkable items and
custom effects such as mana or stamina.

## What the mod does

- The food bar stays full, starvation and vanilla natural regeneration are removed, and any food can be
  eaten at any time, even at full health (`disableHunger`, enabled by default; server config).
- The hunger bar is hidden on the HUD (client config).
- A consumed item applies a list of effects: flat HP, a percentage of max HP, or effects supplied by
  other mods. Negative amounts deal damage. Effects are spread over a configurable number of ticks,
  are saved with the entity, and keep running after a reload.
- Coloured popups appear above the hotbar (`+5 HP` in green, `-2 HP` in red), and the same coloured
  lines are added to item tooltips (`+8 HP over 8 s`). Colours and visibility are configurable.
- All vanilla food and drink items are configured in
  `data/healingreimagined/data_maps/item/nourishment.json`. By default they heal an amount equal to
  their vanilla nutrition HP over `nutrition × 20` ticks; golden apples, rotten flesh, spider eyes,
  poisonous potatoes, pufferfish and enchanted golden apples have special values.
- Food from other mods with the vanilla `minecraft:food` component is converted automatically:
  `nutrition × hpPerNutrition` HP over `nutrition × ticksPerNutrition` ticks (server config).
- Vanilla item effects (golden apple regeneration, poisoning from rotten flesh, etc.) still work;
  only the "nutrition" part is replaced.

## Installation

Install [NeoForge 21.1.268 or newer for Minecraft 1.21.1](https://neoforged.net/), then put the mod
jar into the `mods` folder. To build from source, run `./gradlew build` (Java 21) and use the jar from
`build/libs/`.

## Testing command

`/healingreimagined sethealth <hp> [target]` (short alias: `/sethp <hp> [target]`) sets a player's
health directly, bypassing nourishment. `1 HP` is half a heart, values are clamped to the target's max
health, and any running timed nourishment effects are cleared so the value stays put. Without
`target` it affects the executing player; from the console a target is required. Permission level 2
(op) is needed. Example: `/sethp 6` sets the player to 3 hearts.

## Configuration

### Server config (`config/healingreimagined-server.toml`)

| Option | Default | Meaning |
| --- | --- | --- |
| `disableHunger` | `true` | Keep the food bar full, remove starvation and natural regeneration, allow eating at any time. |
| `convertFoodComponents` | `true` | Convert modded food that has no explicit nourishment of its own. |
| `hpPerNutrition` | `1.0` | HP restored per vanilla nutrition point by automatic conversion. |
| `ticksPerNutrition` | `20` | Ticks used to spread that healing (20 ticks = 1 second). |

### Client config (`config/healingreimagined-client.toml`)

| Option | Default | Meaning |
| --- | --- | --- |
| `hideHungerBar` | `true` | Hide the food bar while hunger is disabled. |
| `showPopups` | `true` | Show floating text above the hotbar. |
| `popupLifetimeTicks` | `50` | How long a popup stays on screen. |
| `popupMaxLines` | `6` | Maximum number of popups shown at once. |
| `popupYOffset` | `0` | Vertical offset of popups in pixels (negative = higher). |
| `showTooltips` | `true` | Add coloured nourishment lines to item tooltips. |

## Datapacks

Add or override values in `data/<namespace>/data_maps/item/nourishment.json`:

```json
{
  "values": {
    "minecraft:apple": {
      "effects": [
        { "type": "healingreimagined:health", "amount": 4, "duration": 80 }
      ]
    },
    "minecraft:golden_apple": {
      "effects": [
        { "type": "healingreimagined:health", "amount": 20, "mode": "percent_max_health", "duration": 120 }
      ]
    },
    "minecraft:enchanted_golden_apple": {
      "effects": [
        { "type": "healingreimagined:health", "amount": 100, "mode": "percent_max_health", "duration": 200 }
      ]
    },
    "minecraft:pufferfish": {
      "effects": [
        { "type": "healingreimagined:health", "amount": -4, "duration": 100, "color": "#AA00AA" }
      ]
    }
  }
}
```

Fields of `healingreimagined:health`:

| Field | Default | Meaning |
| --- | --- | --- |
| `amount` | required | HP (`1.0` = half a heart) or percent; negative values deal damage. |
| `mode` | `flat` | `flat` or `percent_max_health`. |
| `duration` | `0` | Ticks to spread the effect over; `0` applies it instantly. |
| `interval` | `5` | Ticks between portions while the effect is running. |
| `lethal` | `false` | If `false`, damage never reduces health below 1 HP. |
| `damage_type` | `minecraft:magic` | Damage type used for negative amounts. |
| `color` | green / red | Override for the popup and tooltip colour, `"#RRGGBB"`. |

The data map applies to items that can already be eaten or drunk. For your own items, use the API
below or attach the `healingreimagined:nourishment` data component to a stack.

## API for mod developers

### Your own items

```java
// Eatable item: 6 HP over 6 seconds + 10 mana over 6 seconds (ManaEffect is your own effect, see below)
ITEMS.register("energy_bar", () -> new NourishmentItem(new Item.Properties(),
        Nourishment.of(HealthEffect.flat(6, 120), new ManaEffect(10, 120))));

// Drink: drinking animation and sounds, leaves a glass bottle behind
ITEMS.register("health_tonic", () -> new NourishmentDrinkItem(new Item.Properties().stacksTo(16),
        Nourishment.of(HealthEffect.percent(30, 100)), 1.2F, Items.GLASS_BOTTLE));
```

You can also implement `NourishmentProvider` on your own `Item` class, attach the
`healingreimagined:nourishment` component to a stack, or define the item in a datapack. Lookup order:
component → `NourishmentProvider` → data map → automatic conversion of `minecraft:food`.

### Your own effects (mana, stamina, ...)

```java
public record ManaEffect(float amount, int duration) implements NourishmentEffect {
    public static final MapCodec<ManaEffect> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.FLOAT.fieldOf("amount").forGetter(ManaEffect::amount),
            Codec.INT.optionalFieldOf("duration", 0).forGetter(ManaEffect::duration)
    ).apply(i, ManaEffect::new));

    @Override public NourishmentEffectType<?> type() { return MyMod.MANA.get(); }

    @Override public void apply(LivingEntity entity, float portion) {
        // portion is in (0, 1]; all portions of one effect add up to exactly 1
        ManaApi.add(entity, amount * portion);
    }

    @Override public Component describe() {
        return Component.literal("+" + amount + " mana")
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x5555FF)));
    }
}

// Register the type so the effect can also be used in datapacks
DeferredRegister<NourishmentEffectType<?>> TYPES =
        DeferredRegister.create(NourishmentRegistries.EFFECT_TYPE_KEY, "mymod");
Supplier<NourishmentEffectType<ManaEffect>> MANA =
        TYPES.register("mana", () -> new NourishmentEffectType<>(ManaEffect.CODEC));
```

After registration the effect is available in JSON as
`{ "type": "mymod:mana", "amount": 10, "duration": 120 }`. The engine handles spreading it over time,
saving it with the entity, and showing the popup and tooltip, so an effect only applies its portion.

### Other entry points

- `NourishmentApi.apply(entity, nourishment)` — apply nourishment without an item (potions, blocks, commands).
- `NourishmentApi.resolve(stack)` — inspect what an item does.
- `NourishmentConsumeEvent` — cancel or modify effects before they are applied (server, `NeoForge.EVENT_BUS`).

## Known limitations

- Cake is a block and still uses the old food code, so eating it does not apply nourishment.
- Natural regeneration is disabled together with hunger; heal with food, potions and similar effects.

## License

MIT — see [LICENSE](LICENSE). See [CHANGELOG.md](CHANGELOG.md) for release notes.
