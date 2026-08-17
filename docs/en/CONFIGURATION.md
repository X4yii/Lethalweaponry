# Configuration Reference: LethalWeaponry

Configuration files are located in:

```text
config/lethalweaponry/
```

---

## Configuration Files

| File | Scope | Purpose |
| --- | --- | --- |
| `items.json` | Balance | Weapon statistics (damage, attack speed, durability) and base skill parameters per material for WarHammer, Katana, Scythe, and Chain Blade. |
| `server.json` | Server | Mechanics toggles and global gameplay multipliers. |
| `client.json` | Client | Particle rendering, HUD positioning, language selection, and UI alerts. |

---

## `items.json`

Contains properties for each material tier (`wood`, `stone`, `iron`, `gold`, `diamond`) organized by weapon type.

### Common Base Properties
*   **`baseDamage`** *(float)*: Base attack damage.
*   **`attackSpeed`** *(float)*: Base attack speed.
*   **`durability`** *(int)*: Maximum durability.
*   **`skillCooldownSeconds`** *(float)*: Primary skill cooldown in seconds.

### `warhammer` Properties
*   **`abilities`**:
    *   **`stunDurationSeconds`** *(float)*: Primary target stun duration.
    *   **`stunAmplifier`** *(int)*: Potion level for primary stun.
    *   **`aoeRadius`** *(float)*: Ground Slam radius.
    *   **`aoeDamage`** *(float)*: Ground Slam damage.
    *   **`aoeStunDurationSeconds`** *(float)*: Secondary target stun duration.
    *   **`aoeStunAmplifier`** *(int)*: Potion level for secondary stun.

### `katana` Properties
*   **`bleeding`**:
    *   **`maxLevels`** *(int)*: Max bleeding stacks.
    *   **`baseDurationSeconds`** *(float)*: Stack duration.
    *   **`damagePerLevel`** *(float)*: Periodic damage per stack level.
    *   **`tickIntervalSeconds`** *(float)*: Interval between damage ticks.
    *   **`decaySeconds`** *(float)*: Duration before stacks decay.
*   **`bloodPact`**:
    *   **`range`** *(float)*: Max range to establish tether.
    *   **`drainPercent`** *(float)*: Percentage of damage converted to healing (0.0 to 1.0).
    *   **`tetherBreakDistance`** *(float)*: Max distance before tether snaps.
    *   **`maxTargets`** *(int)*: Max linked targets (capped at 3).
    *   **`fieldRadius`** *(float)*: Radius of the repulsion field.
    *   **`repulsionForce`** *(float)*: Physical push force on non-linked mobs.
    *   **`attractionForce`** *(float)*: Physical pull force toward linked targets.
    *   **`baseDurationSeconds`** *(float)*: Base pact duration.
    *   **`hitBonusSeconds`** *(float)*: Extra time awarded per hit.
    *   **`damagePenaltySeconds`** *(float)*: Time deducted when hit by linked targets.
    *   **`aoeAttackSize`** *(float)*: AABB collision size for cleave.
    *   **`fatalityMultiplier`** *(float)*: Damage multiplier on successful Fatality.

### `scythe` Properties
*   **`scythe`**:
    *   **`maxEssence`** *(int)*: Max essence capacity.
    *   **`essencePerKill`** *(int)*: Essence gained per kill.
    *   **`essencePerHit`** *(int)*: Essence gained per hit.
    *   **`executeThreshold`** *(float)*: HP threshold for instant execution (e.g. `0.35` = 35% HP).
    *   **`slownessDurationTicks`** *(int)*: Slowness duration applied on hit.
    *   **`slownessLevel`** *(int)*: Slowness amplifier.

### `chainblade` Properties
*   **`chainblade`**:
    *   **`reach`** *(float)*: Max travel range in blocks before projectile returns.
    *   **`pullForce`** *(float)*: Pull force applied to hooked enemies.
    *   **`jumpHeightBonus`** *(float)*: Jump boost height bonus when dual-wielding.
    *   **`stunDurationTicks`** *(int)*: Stun duration applied during Jump Hit skill.
    *   **`damageMultiplier`** *(float)*: Impact damage multiplier for Jump Hit.
    *   **`lateralSpeedBonus`** *(float)*: Lateral strafe movement speed multiplier.

---

## `server.json`

Server-side logical toggles and multipliers.

### `warhammer`
*   **`stunDurationMultiplier`** *(float, default: 1.0)*: Stun duration multiplier.
*   **`enableAOE`** *(boolean, default: true)*: Enables Ground Slam shockwave.
*   **`enableStun`** *(boolean, default: true)*: Enables Stun status effect.
*   **`serverAoeParticleSyncDistance`** *(double, default: 64.0)*: Particle sync distance.

### `katana`
*   **`bleedingDamageMultiplier`** *(float, default: 1.0)*: Multiplies bleed damage.
*   **`bleedingDurationMultiplier`** *(float, default: 1.0)*: Multiplies bleed duration.
*   **`bloodPactRangeMultiplier`** *(float, default: 1.0)*: Multiplies tether range.
*   **`bloodPactDrainMultiplier`** *(float, default: 1.0)*: Multiplies lifesteal.
*   **`enableBleeding`** *(boolean, default: true)*: Enables Bleeding.
*   **`enableBloodPact`** *(boolean, default: true)*: Enables BloodPact.
*   **`enableSRPBypass`** *(boolean, default: true)*: Bypasses Scape and Run Parasites adaptations.

### `chainblade`
*   **`chainBladeEnableJumpHit`** *(boolean, default: true)*: Enables Jump Hit active skill.

---

## `client.json`

Client-side visual and UI preferences.

### `aoeParticles`
*   **`aoeEnabled`** *(boolean, default: true)*: Enables Ground Slam debris.
*   **`aoeParticleCountMultiplier`** *(float, default: 1.0)*: Particle count multiplier.
*   **`aoeParticleDensityMultiplier`** *(float, default: 1.0)*: Particle density multiplier.
*   **`aoeHeightMultiplier`** *(float, default: 1.0)*: Upward debris velocity.

### `combatVisuals`
*   **`bloodPactEnabled`** *(boolean, default: true)*: Enables tether visual lines.
*   **`bloodPactParticleCount`** *(int, default: 5)*: Orbiting blood particle density.
*   **`bleedingParticleEnabled`** *(boolean, default: true)*: Enables bleed splash particles.

### `ui`
*   **`uiOverlayPosition`** *(int, default: 0)*: HUD overlay position (`0`: Bottom-Right, `1`: Bottom-Center, `2`: Bottom-Left, `3`: Top-Right, `4`: Top-Left, `5`: Hidden).
*   **`showDevWarning`** *(boolean, default: true)*: Enables warning popups.
*   **`showGuideButton`** *(boolean, default: true)*: Displays the "LW Guide" button on the main menu.
*   **`language`** *(string, default: "en")*: UI language (`"en"` or `"es"`).
