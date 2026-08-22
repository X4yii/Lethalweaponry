# Configuration Reference: LethalWeaponry

Configuration files are located in:

```text
config/lethalweaponry/
```

---

## Configuration Files

| File | Scope | Purpose |
| --- | --- | --- |
| `items.json` | Balance | Weapon statistics (damage, attack speed, durability) and base skill parameters. |
| `server.json` | Server | Mechanics toggles and global multipliers. |
| `client.json` | Client | Particle limits, language, and UI alerts. |
| `enchants.json` | Balance | Exclusive enchantment configurations (damage, chances, healing caps). |
| `hud.json` | Client | Dynamic HUD element positions saved by the visual HUD Editor. |

---

## `items.json`

Contains properties for each material tier organized by weapon.

### Common Base Properties
*   **`baseDamage`** *(float)*: Base attack damage.
*   **`attackSpeed`** *(float)*: Base attack speed.
*   **`durability`** *(int)*: Maximum durability.
*   **`skillCooldownSeconds`** *(float)*: Primary skill cooldown in seconds.

### Specific Properties
Weapons feature specific subcategories (e.g., `warhammer.abilities`, `katana.bleeding`, `scythe.scythe`, `chainblade.chainblade`) that control effect durations, attack radiuses, pull forces, and scalable damage for each ability.

---

## `enchants.json`

Controls the numerical balance of the mod's four exclusive enchantments.

*   **`devolutionChance`** *(float)*: Probability (0.0 to 1.0) to subtract an additional point passively.
*   **`devolutionPointsL1/L2/L3`** *(int)*: Adaptation points deducted per level.
*   **`hemophiliaDamagePercent`** *(float)*: Percentage of max health dealt as damage.
*   **`hemophiliaBossModifier`** *(float)*: Damage limiter applied to boss entities.
*   **`soulHarvestChanceL1/L2/L3`** *(float)*: Healing orb spawn probability per level.
*   **`soulHarvestMinHeal` / `soulHarvestMaxHeal`** *(float)*: Minimum and maximum healing percentage limits.
*   **`severanceDuration`** *(float)*: Duration in seconds for the armor reduction effect.

---

## `server.json`

Server-side logical toggles and multipliers.

### `warhammer`
*   **`stunDurationMultiplier`** *(float, default: 1.0)*: Stun duration multiplier.
*   **`enableAOE`** / **`enableStun`** *(boolean)*: Core mechanics toggles.

### `katana`
*   **`bleedingDamageMultiplier`** / **`bleedingDurationMultiplier`** *(float)*: Adjusts bleed impact.
*   **`bloodPactRangeMultiplier`** / **`bloodPactDrainMultiplier`** *(float)*: Adjusts tether range and lifesteal.
*   **`enableBleeding`** / **`enableBloodPact`** *(boolean)*: Mechanics toggles.
*   **`enableSRPBypass`** *(boolean)*: Bypasses Scape and Run Parasite adaptations if enabled.

### `chainblade`
*   **`chainBladeEnableJumpHit`** *(boolean)*: Enables the dual jump attack.

---

## `client.json`

### `aoeParticles` and `combatVisuals`
Allows disabling (`false`) or modifying the quantity and density (`Multiplier`) of Ground Slam particles, blood tethers, and bleed splashes to optimize performance.

### `ui`
*   **`showDevWarning`** *(boolean)*: Enables experimental warning popups.
*   **`showGuideButton`** *(boolean)*: Displays the guide button on the main menu.
*   **`language`** *(string)*: Mod GUI language (`"en"` or `"es"`).

---

## `hud.json`

Automatically generated when using the in-game **HUD Editor**. Stores absolute `X` and `Y` coordinates of the three main panels (`cooldowns`, `crosshair_cooldowns`, and `blood_pact`). Manual editing is not recommended; use the interactive interface instead.
