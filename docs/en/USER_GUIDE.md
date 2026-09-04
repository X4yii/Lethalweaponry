# LethalWeaponry — User Guide

**Version:** r1.0b9 | Minecraft Forge 1.12.2

LethalWeaponry adds four specialized weapon types, each with unique combat mechanics, active abilities, and an exclusive forging station.

---

## 1. Lethal Forge

Mod weapons cannot be crafted in a standard crafting table. They must be forged in the **Lethal Forge**.

**Forge Crafting Recipe:**
- Top Row: `[Empty]` `[1 Iron Block]` `[Empty]`
- Middle Row: `[1 Obsidian]` `[1 Lava Bucket]` `[1 Obsidian]`
- Bottom Row: `[1 Obsidian]` `[1 Crafting Table]` `[1 Obsidian]`

**Usage:**
The interface allows you to select the weapon (WarHammer, Katana, Scythe, Chain Blade) and the material (Wood, Stone, Iron, Gold, Diamond). Some weapons require sticks and string. Full recipes can be viewed using **Just Enough Items (JEI)**.

---

## 2. WarHammer

Heavy weapon focused on crowd control and area-of-effect damage.

### Stun & Ground Slam
Attacking an enemy while falling (critical hit) triggers two simultaneous effects:
1. **Stun:** The primary target is immobilized and its AI is suspended.
2. **Ground Slam:** Generates a radial shockwave that damages and briefly stuns all nearby enemies. The radius and duration scale with fall height.

### Fall Damage Cancellation
Landing while holding the WarHammer and pressing **Shift** negates all fall damage and generates a Ground Slam around you.

### Skybreaker
Holding **Shift** + Look down + **Right Click** launches you into the air (requires full cooldown). The resulting fall damage is automatically canceled. Landing with **Shift** held generates a massive Ground Slam.

---

## 3. Katana

Fast weapon that applies stacking bleeding damage and territorial control.

### Bleeding
Any impact with the Katana applies bleeding stacks to the target, dealing periodic damage that ignores armor. More stacks result in faster damage ticks.

### Scythe Slash (Wave Attack)
Fully charged attacks (100% cooldown) project a physical horizontal wave. It slashes multiple enemies in front of you, dealing full weapon damage and applying bleeding stacks.

### Blood Pact
Pressing **Shift** + **Right Click** on an enemy establishes a link between the player and nearby targets. The player will gain movement speed and attack speed while the pact is active.
- Increases movement and attack speed.
- Taking damage from a linked enemy drastically reduces the remaining pact time.

### Fatality
Hitting a linked enemy consumes the total damage stored during the BloodPact into a single massive strike, healing the player and ending the link immediately.

---

## 4. Scythe

Execution weapon focused on frontal area slashing and resource regeneration.

### Scythe Slash (Wave Attack)
Like the Katana, fully charged attacks launch a piercing horizontal projectile. This wave instantly destroys vegetation, cobwebs, and fragile blocks.

### Essence & Slowness
Every hit applies slowness to the enemy. Killing enemies drops Essence Orbs that the player absorbs to fill the weapon's meter.

### E-Dash and Execution
With a full Essence meter, holding **Shift** + **Right Click** consumes all essence to dash forward, granting temporary damage immunity.
If you impact entities during this dash: any enemy below the execution threshold (default 35% health) is instantly killed. If above the threshold, they receive multiplied damage that ignores armor resistance.

---

## 5. Chain Blade

Hybrid throwable weapon designed for Dual Wielding.

### Dual Combat
- **Left Click:** Melee attack and throws the primary blade.
- **Right Click:** Throws the secondary (off-hand) blade independently.
When dual wielding, the player gains passive attributes (jump boost, lateral speed, and aerial immunity against grounded attacks), always using the highest values from the equipped materials.

### Jump Hit
Holding **Shift** + **Right Click** with both blades equipped throws both simultaneously. Grappling an enemy launches the player upwards while dragging the target violently to the ground, dealing double damage and stunning them for 1 second.

---

## 6. Enchantments

Exclusive to LethalWeaponry weapons:

*   **Devolution (Level I-III):** Exclusive to Katana, WarHammer, and Scythe. Reduces SRP parasite adaptation points and has a chance to subtract points passively.
*   **Hemophilia (Level I):** Exclusive to Katana. Bleeding deals bonus damage equal to a percentage of the enemy's max health (capped on bosses).
*   **Soul Harvest (Level I-III):** Exclusive to Scythe. Chance to generate healing orbs when striking enemies with basic attacks.
*   **Severance (Level I):** Exclusive to WarHammer. Critical attacks significantly reduce the target's armor temporarily.

---

## 7. Interfaces (HUD & Config)

### HUD Editor
The mod features on-screen indicators for ability cooldowns, blood pacts, and dual wield status.
To reposition the HUD, enter the world, press the configured key or use the Mod Options menu to open the **HUD Editor**. You can drag, drop, and snap each visual panel. Holding **Shift** reveals all hidden elements for easy repositioning.

### Configuration Menu
All server logic and client preferences are accessible in-game via a redesigned interface featuring collapsible categories and a real-time search bar.
