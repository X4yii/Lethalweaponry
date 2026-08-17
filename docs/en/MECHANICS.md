# Technical Specifications & Formulas

Comprehensive equations, attribute modifiers, impact physics, and networking architecture for **LethalWeaponry**.

---

## 1. Bleeding Mechanics

Computed via `IBleedingCapability`. The bleed stack level ($L$) dictates periodic damage, decay rates, and tick intervals.

### Damage Per Tick Equation
$$\text{Damage} = \text{damagePerLevel} \times \left(0.5 + 0.25 \times (L - 1)\right)$$

### Duration & Decay
When `ticksUntilDecay` reaches zero, $L$ decreases by 1 and the timer resets:
$$\text{ticksUntilDecay} = \text{baseDuration} \times \max\left(0.4, \; 2.0 - (L - 1) \times 0.3\right)$$

### Damage Tick Interval
$$\text{ticksUntilDamage} = \max\left(5, \; \text{configTickInterval} \times \text{multiplier}\right)$$

Where multiplier evaluates to:
*   **Level 1:** $\times 4.0$
*   **Level 2:** $\times 2.5$
*   **Level 3:** $\times 1.5$
*   **Level 4:** $\times 1.0$
*   **Level 5+:** $\max\left(0.5, \; 1.0 - (L - 4) \times 0.1\right)$ (minimum $\times 0.5$ at Level 9)

---

## 2. Stun Mechanics

Applied under `lethalweaponry:stun`.

### Server-Side Physics & AI
*   **Attribute:** Modifies `SharedMonsterAttributes.MOVEMENT_SPEED` by $-100\%$ (Value: `-1.0D`, Operation: `2`).
*   **Motion:** In `LivingUpdateEvent`, zeroes horizontal motion:
    *   `motionX = 0.0D`, `motionZ = 0.0D`
    *   `motionY = \min(motionY, 0.0D)` (allows gravitational fall, blocks jumping)
*   **Mob AI:** Clears pathfinding navigator (`clearPath()`) and targets (`setAttackTarget(null)`).
*   **Rotation:** Yaw and pitch angles are locked server-side and enforced via NBT.

### Client-Side Mouse Override
*   `StunMouseHelper` intercepts `mouseXYChange()` to set raw mouse deltas to `deltaX = 0` and `deltaY = 0` while stunned.

---

## 3. BloodPact Mechanics

Stored on the player via `IBloodPactCapability`.

### Madness-Based Modifiers ($M$, 0 to 100)
*   **Movement Speed:** $\text{Boost} = \left(\frac{M}{100.0}\right) \times 0.20$ (Operation: `2`, up to $+20\%$).
*   **Attack Speed:** $\text{Boost} = \left(\frac{M}{100.0}\right) \times 0.50$ (Operation: `2`, up to $+50\%$).
*   **Reach Distance:** $+1.0D$ constant (Operation: `0`).

### Blood Field Physics
*   **Attraction (Linked Targets):**
    $$\Delta v = \text{attractionForce} \times \text{Normalize}(\vec{pos}_{\text{player}} - \vec{pos}_{\text{mob}})$$
*   **Repulsion (Non-Linked Enemies within radius $R$):**
    $$\text{force} = \left(\frac{R - \text{dist}}{R}\right) \times \text{repulsionForce}$$
    $$\Delta v_x = \text{force} \times \frac{dx}{\text{dist}}, \quad \Delta v_z = \text{force} \times \frac{dz}{\text{dist}}, \quad v_y = \max(v_y, 0.08D)$$

### Blood Burst Explosion
$$\text{Burst Damage} = \frac{\text{accumulatedDamage}}{3.0}$$

---

## 4. Scythe Mechanics — Slash Wave, Essence & E-Dash
 
### Slash Wave (`EntityScytheSlash`)
Triggered in `onEntitySwing` when `player.getCooledAttackStrength() >= 0.9F`. Creates a 4.0 × 1.0 × 1.5 block frontal bounding box dealing full weapon attack damage.

### Essence Orbs (`EntityEssenceOrb`)
Spawned in `onLivingDeath` when slain with a Scythe. Orbs gravitate toward the player within an 8-block radius, awarding `essencePerHit * 3` essence points.

### E-Dash & Execution
Directional velocity boost `motion = look * 2.0`. If $\text{currentHp} / \text{maxHp} \le \text{executeThreshold}$, deals absolute execution damage:
$$\text{Execution Damage} = \text{maxHp} \times 10.0$$
Otherwise, deals $\text{baseDamage} \times \text{eDashDamageMultiplier}$ and applies Bleeding.

---

## 5. Chain Blade Mechanics — 3D Physics & Jump Hit

### Homing Calculation
Projectiles dynamically adjust trajectory toward targets within view angle:
$$\vec{d}_{\text{new}} = \text{Normalize}\left(\vec{d}_{\text{current}} \times (1 - \alpha) + \vec{d}_{\text{target}} \times \alpha\right) \times |\vec{v}_{\text{current}}|$$
Where $\alpha = 0.40$ (homing strength).

### Reach & Return
Projectiles automatically return when:
$$\text{distance}^2(\text{thrower}, \text{projectile}) \ge \text{reach}^2$$

### Jump Hit Physics
When the primary blade strikes an entity:
*   **Player Upward Leap (5 blocks):**
    $$v_y = \sqrt{0.16 \times (1.25 + \text{jumpHeightBonus})}$$
*   **Target Downward Pulldown:**
    $$\vec{v}_{\text{mob}} = \text{Normalize}(\vec{pos}_{\text{player}} - \vec{pos}_{\text{mob}}) \times 2.0, \quad v_{y,\text{mob}} = -1.5D$$
*   **Damage & Stun:** $\text{Damage} = \text{baseDamage} \times \text{damageMultiplier}$, Stun injected at 20 ticks.

---

## 6. Lethal Forge — Dynamic Geometry & RayTracing

*   **Collision Boxes:** Extracted dynamically at startup by parsing `from`/`to` element coordinates in `lethal_forge.json`.
*   **Hollow RayTracing:** `collisionRayTrace` iterates all individual component boxes, enabling precise crosshair targeting through the empty spaces between the forge's pillars.
