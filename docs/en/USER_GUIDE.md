# LethalWeaponry — User Guide

**Version:** r1.0b6 | Minecraft Forge 1.12.2

LethalWeaponry adds two types of weapons to Minecraft, each with specific combat mechanics, status effects, a crafting station, and configurable parameters.

---

## Getting Started

### The Hammer Forge

Neither the WarHammer nor the Katana can be crafted at a standard Crafting Table. Both require the **Hammer Forge**, a dedicated crafting station exclusive to this mod.

**Recipe:**
- 1 Iron Block
- 2 Iron Ingots
- 1 Crafting Table (center)

Interact with the Hammer Forge to open its interface. From there:
- Use the **outer tabs** to switch between WarHammer and Katana.
- Use the **top selector** to choose the desired material (Wood, Stone, Iron, Gold, Diamond).
- The ingredient list updates dynamically. Click **Forge** when all materials are available.
- The interface automatically pre-selects the best material found in the inventory.

**JEI Integration:** All Hammer Forge recipes are visible in Just Enough Items under the Hammer Forge category.

---

## WarHammer

A crowd-control weapon designed to immobilize groups of enemies simultaneously.

### Critical Hit — Stun + Ground Slam

Scoring a **critical hit** (falling while attacking) triggers two effects:

**1. Stun**
The primary target receives the `lethalweaponry:stun` effect:
- Movement speed is reduced to zero.
- Horizontal motion and jumping are completely blocked (gravity still applies).
- AI pathfinding and attack targeting are cleared for mobs.
- Players under stun cannot move their camera.
- The target's rotation is locked on the server to prevent visual desynchronization.
- **Note:** The total duration of the Stun effect is reduced by 50% when applied to players.

**2. Ground Slam (AoE)**
An area-of-effect shockwave expands around the primary target:
- All entities within the configured radius take damage.
- Secondary targets also receive a shorter Stun effect.
- Block-breaking particles are spawned based on the block beneath the impact point.
- The radius, damage, and stun durations scale with fall distance if the player was airborne.

### Skybreaker (Active Skill)

The **Skybreaker** is the WarHammer's active ability. It launches the player upward, then allows a powered landing.

**Activation:** Hold **Shift** + **Right-Click** while looking **upward** (camera pitched more than 45° up).

**Effect:**
- The player is launched approximately 15 blocks upward with directional momentum from the look vector.
- Fall damage from this launch is **automatically cancelled**.
- While airborne with the immunity active, the player is immune to knockback.

**Landing — Ground Slam:**
If the player is holding **Shift** when landing after a Skybreaker leap:
- A Ground Slam is triggered centered on the **player** (not a target).
- The slam radius, damage, and stun scale with the distance fallen.

**Cooldown:** Tracked per-material in the item's NBT. Displayed in the HUD as the **"S" bar**.

---

## Katana

Sustained damage sword that builds up bleeding stacks and allows entity manipulation through the BloodPact system.

### Bleeding

**Application:**
- **Any successful hit** (normal, critical, sprint, or sweep) immediately applies Bleeding.
- Successive applications increase the stack level, up to the configured maximum.

**Behavior:**
- Deals periodic **magic damage** (ignores armor).
- Higher stack levels tick **faster** but decay more rapidly.

**Visual:** Blood particle effects appear on the target with each damage tick. The bleeding level is synced to nearby players.

### Madness & BloodPact (Active Skill)

The BloodPact is the Katana's primary skill. It creates a supernatural link between the wielder and nearby enemies.

**Activation:** Automatic upon filling the Madness meter to 100.

**What happens on activation:**
- The targeted enemy and up to 2 additional nearby enemies are **linked**.
- A timer (radial Blood Clock) begins counting down.
- **Penalty:** Taking damage from a linked enemy reduces the pact duration by 10 seconds (or 4 seconds if the enemy is an SRP Parasite).

**Passive effects while active:**

| Effect | Details |
|---|---|
| Lifesteal | A percentage of damage dealt to linked targets is converted to healing |
| Attribute Buffs | Movement Speed and Attack Speed increase based on Madness |
| Particles | Blood particles orbit both the player and the enemy |

### Fatality

Hitting a linked enemy with perfect timing (sweet spot) during a BloodPact unleashes a devastating attack.
- Consumes all your Madness and accumulated damage in a single massive strike.
- Heals you for 50% of the damage dealt.
- Instantly ends the pact and clears all particles.

### Blood Burst

If the pact time expires before performing a Fatality, the damage accumulated throughout combat detonates.
- Orbiting blood particles fly toward the enemy, exploding.
- Grants a slight heal to the player if the target dies from the explosion.

### Enhanced AoE Sweep

While using the Katana, normal sweep attacks (cleave) deal **100% (1x)** of your base damage to all secondary targets and also applies Bleeding to them.

### Ping-Pong Skill (Legacy)

While BloodPact is active, Right-Clicking toward a linked target launches them. Hitting them as they return deals bonus damage.

### SRP Compatibility

By default, all Katana damage (basic attacks, sweeps, and Bleeding) is dealt using a special absolute damage type that ignores Scape and Run Parasites adaptations. This can be disabled in the Server Configuration.

---

## HUD

When holding a WarHammer or Katana, a custom UI overlay appears on screen.

### Cooldown Indicators

Each indicator is a 24×24 icon panel showing the held weapon with a fill overlay:

| Indicator | Color | Meaning |
|---|---|---|
| (no label) | Dark | Vanilla attack cooldown (standard Minecraft) |
| **P** | Red | Ground Slam / critical skill cooldown |
| **S** | Blue | Skybreaker leap cooldown |

A golden border replaces the dark border when a cooldown is fully charged.

### BloodPact HUD (Katana only)

While BloodPact is active, additional information appears near the cooldown panel:
- **Locura / Madness** — current Madness level (0–100) below the bar.
- **Blood Clock** — Radial timer filling with blood indicating remaining duration.
- **Ping-Pong Alert** — Pulsing "¡GOLPEA!" alert during this legacy phase.

### HUD Position

The HUD position is configurable in `config/lethalweaponry/client.json`:

| Value | Position |
|---|---|
| `0` | Bottom Right |
| `1` | Bottom Center (above hotbar) |
| `2` | Bottom Left |
| `3` | Top Right |
| `4` | Top Left |
| `5` | Hidden |

---

## Materials

Both weapon types are available in five materials, each with different base statistics:

| Material | Tier | Notes |
|---|---|---|
| Wood | 1 | Lowest stats, fastest to obtain |
| Stone | 2 | — |
| Iron | 3 | Standard tier |
| Gold | 4 | High speed, low durability |
| Diamond | 5 | Highest stats |

All statistics (damage, attack speed, durability, skill cooldowns, bleeding values, BloodPact parameters) are fully configurable per-material in `config/lethalweaponry/items.json`.

---

## Configuration

Configuration files are located in `config/lethalweaponry/`. The in-game configuration screen is accessible from the mod list or via the **Config** button in the Changelog screen. Hovering over any setting will display a short tooltip with additional information.

### items.json
Weapon statistics and ability values per material. See the [Configuration Reference](CONFIGURATION.md) for the full parameter list.

### server.json
Global server-side toggles and multipliers:
- Enable/disable Stun, AOE, Bleeding, and BloodPact independently.
- Toggle Katana's native SRP adaptation bypass.
- Global multipliers for damage, duration, range, and lifesteal.

### client.json
Client-side visual settings:
- Particle toggles and density multipliers for AOE, bleeding, and BloodPact visuals.
- HUD overlay position.
- UI language selection (`en` / `es`).
- Developer warning popup toggle.

---

## Changelog & In-Game Guide

The **LW Guide** screen is accessible from the main menu, providing quick reference for all weapons. The Changelog remains available in the `docs/changelogs` folder.
