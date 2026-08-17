# LethalWeaponry — User Guide

**Version:** r1.0b7 | Minecraft Forge 1.12.2

LethalWeaponry adds four specialized weapon types to Minecraft, each featuring unique combat mechanics, custom status effects, a dedicated forging station, and fully customizable configuration parameters.

---

## Getting Started

### The Lethal Forge

None of the weapons in this mod can be crafted in a vanilla Crafting Table. All require the **Lethal Forge**, the mod's dedicated forging station.

**Block Properties:**
- **Hardness:** 15.0F | **Explosion Resistance:** 1200.0F
- **Harvest Tool:** Iron Pickaxe or better (`HarvestLevel: 2`).
- **Sound:** Stone (`SoundType.STONE`).
- **3D Hitbox:** Dynamic physical collision and crosshair targeting (RayTrace) matching the exact JSON geometry and pillars of the 3D model.

**Crafting Table Recipe:**
- **Top Row:** `[Empty]` `[1 Iron Block]` `[Empty]`
- **Middle Row:** `[1 Obsidian]` `[1 Lava Bucket]` `[1 Obsidian]`
- **Bottom Row:** `[1 Obsidian]` `[1 Crafting Table]` `[1 Obsidian]`

Interacting with the Lethal Forge opens its custom crafting interface:
- Side tabs allow switching between WarHammer, Katana, Scythe, and Chain Blade.
- The top material selector allows choosing the desired tier (Wood, Stone, Iron, Gold, Diamond).
- Ingredient counts update dynamically. Click **Forge** once all required items are in your inventory.
- The interface automatically selects the best available tier found in your inventory.

**JEI Integration:** All Lethal Forge recipes are registered in Just Enough Items under the **Lethal Forge** category.

---

## WarHammer

Heavy crowd-control weapon designed to stun and deal area-of-effect damage.

### Critical Hit — Stun + Ground Slam

Landing a **critical hit** (attacking while falling) triggers two distinct effects:

**1. Stun**
The primary target receives the `lethalweaponry:stun` effect:
- Movement speed drops to zero.
- Horizontal movement and jumping are completely blocked (gravity still applies).
- Mob AI navigation paths and attack targets are cleared.
- Player targets cannot move their camera.
- Rotation is locked server-side to prevent network desynchronization.
- **Note:** Total Stun duration is halved when applied to players.

**2. Ground Slam (AoE)**
A shockwave expands outward from the primary target:
- All secondary entities within the configured radius take damage and receive a minor stun.
- Ground block debris particles appear based on the block type beneath the impact point.
- Damage, radius, and stun durations scale with fall distance.

### Native Fall Cancellation (Sneak Slam)
Holding **Shift (Sneak)** upon landing from any fall while wielding a WarHammer:
- **Completely negates all fall damage**.
- Automatically unleashes a Ground Slam centered on your position, scaling in strength with fall distance.

### Skybreaker (Active Skill)

**Activation:** Hold **Shift** + **Right-Click** while looking **upward** (camera pitched >45° up).

**Effect:**
- Launches the player approximately 15 blocks into the air.
- Fall damage from this leap is **automatically negated**.
- While airborne, the player is immune to knockback.
- Holding **Shift** upon landing unleashes a massive Ground Slam.

**Cooldown:** Tracked per material tier. Displayed in the HUD as the **"S" bar**.

---

## Katana

High-speed sword focusing on Bleeding stacks and entity control via BloodPact.

### Bleeding

**Application:** Any successful hit (normal, critical, sprint, or sweep) immediately applies Bleeding. Successive hits increment the stack level up to the maximum cap.

**Behavior:**
- Inflicts periodic **magic damage** (bypasses armor).
- Higher stack levels tick faster but decay more rapidly.
- Displays blood particle splashes on the victim.

### Madness & BloodPact (Active Skill)

**Activation:** **Right-Click** on an enemy with the Katana.

**Effects:**
- The target enemy and up to 2 nearby entities become linked.
- A radial Blood Clock timer begins counting down.
- **Lifesteal:** Converts a portion of damage dealt to linked targets into health.
- **Stat Boosts:** Increases movement and attack speed based on Madness.
- **Fatality:** Striking a linked enemy detonates accumulated damage in a devastating finishing blow, healing the player for 50% of the damage dealt.
- **Blood Burst:** Periodic blood explosions if the pact expires without a Fatality.

### Enhanced AoE Sweep
Sweep attacks deal full 100% (1x) base damage to secondary targets and apply Bleeding to all targets struck.

### SRP Compatibility
Katana damage inherently bypasses Scape and Run Parasites adaptations by default (configurable in `server.json`).

---

## Scythe

High-speed execution weapon powered by the Essence system and forward slash projectiles.

### Scythe Slash (Cleave Wave)
- **Mechanic:** Attacking with full attack cooldown (`>= 0.9F`) launches a horizontal cutting wave projectile (`EntityScytheSlash`) forward.
- **Area of Effect:** Slices all entities within a 4-block wide forward arc, dealing full weapon attack damage.

### Essence & Slowness
- **Slowness:** Every hit applies Slowness to the target based on material stats (`slownessDurationTicks`, `slownessLevel`).
- **Essence Orbs (`EntityEssenceOrb`):** Slaying an enemy spawns floating Essence Orbs that gravitate toward you, charging the Scythe's Essence meter (`maxEssence`).
- **Reduced Knockback:** Scythes feature reduced knockback (`knockbackMultiplier`) to keep victims clustered in your slicing path.

### E-Dash & Instant Execution (Active Skill)
**Activation:** Hold **Shift** + **Right-Click** with full Essence (`maxEssence`).
- **Impulse:** Dashes the player forward at high speed, consuming all accumulated Essence.
- **Execution Threshold:** Any enemy caught in the dash with HP at or below the threshold (`executeThreshold`, e.g. 35% HP) is **instantly executed**, taking absolute damage that bypasses armor and resistances.
- **Heavy Bleed:** Enemies above the threshold take heavy multiplied damage (`eDashDamageMultiplier`) and receive a severe Bleeding effect.

---

## Chain Blade

Hybrid weapon designed for simultaneous Dual Wielding, ranged throws, and 3D chain physics.

### Dual Throwing Combat
- **Left-Click:** Standard melee attack. If off cooldown, throws the mainhand blade.
- **Right-Click:** Throws the offhand blade independently without interrupting mainhand attacks.

### 3D Chain Physics & Homing
- **Physical Projectile:** Flies toward your crosshair with smooth homing (`EntityChainBlade`).
- **Dynamic Reach:** Maximum travel distance is governed by the material's configured `reach` stat.
- **3D Tether:** A physical chain cord with catenary curve physics links your hand to the flying blade in real time.
- **Hook & Whip:** Normal throws latch onto targets, lift them into brief suspension, then whip-pull them toward the player while applying Bleeding stacks. Returning blades slice through any enemies in their path.
- **Dynamic Model:** The weapon model temporarily changes to an empty wooden handle until the blade returns.

### Jump Hit (Active Skill)
**Activation:** Hold **Shift** + **Right-Click** while Dual Wielding Chain Blades.
- **Dual Launch:** Fires both chain blades simultaneously toward the crosshair.
- **Hook & Leap:** When the main blade strikes an enemy, the player automatically leaps **5 blocks** into the air (`motionY ~ 0.9`).
- **Brutal Pulldown:** The target enemy is violently pulled toward the player with downward force (`-1.5 Y`), flying directly beneath your feet while airborne.
- **Instant 2x Damage:** Inflicts double damage (`damageMultiplier`) immediately on impact.
- **Delayed Stun:** After 20 ticks (1 second) of pulling and tension, the blade injects the Stun effect (`lethalweaponry:stun`) before returning.

### Dual Wielding Passives
- **Optimal Stat Scaling (`getBestDualWieldStats`):** Dual-wielding resolves the maximum stat value between both hands for all bonuses (`lateralSpeedBonus`, `jumpHeightBonus`, `reach`, etc.).
- **Lateral Speed:** Passively increases sideways strafe movement speed (`lateralSpeedBonus`).
- **Jump Boost:** Passively increases regular jump height (`jumpHeightBonus`).
- **Airborne Ground Immunity:** While airborne, melee attacks from attackers positioned below your feet are completely negated.
- **Crosshair Cooldowns:** Animated meters directly flank the center crosshair displaying the independent cooldown of each hand.

---

## HUD & Configuration

- **HUD Overlays:** Display cooldowns for weapon skills, crosshair cooldown meters for Chain Blades, and the radial Blood Clock for Katana BloodPacts.
- **Configuration (`config/lethalweaponry/`):**
  - `items.json`: Per-material weapon statistics and skill parameters.
  - `server.json`: Global toggles and server multipliers.
  - `client.json`: Particle densities, HUD position, language selection (`en`/`es`), and warning overlays.
