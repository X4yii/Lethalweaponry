[EN]
# WarHammer

Melee weapon that applies Stun effects and area-of-effect damage.

## Critical Hit — Stun & Ground Slam

Scoring a **critical hit** (falling while attacking) triggers two effects:

**1. Stun**
The primary target receives the `lethalweaponry:stun` effect:
- Movement speed is reduced to zero.
- Horizontal motion and jumping are blocked (gravity applies).
- AI pathfinding and attack targeting are cleared for mobs.
- Players cannot move their camera.
- Target rotation is locked on the server.
- **Note:** The total duration of the Stun effect is reduced by 50% when applied to players.

**2. Ground Slam (AoE)**
A shockwave expands around the primary target:
- Entities within the radius take damage and receive a minor stun.
- Block-breaking particles are spawned based on the block beneath the impact point.
- Radius, damage, and stun durations scale with fall distance.

## Native Fall Cancellation (Sneak Slam)
Holding **Shift (Sneak)** upon landing from any fall while wielding a WarHammer:
- **Completely negates all fall damage**.
- Automatically unleashes a Ground Slam centered on your position, scaling in strength with fall distance.

## Skybreaker (Active Skill)

The **Skybreaker** ability launches the player upward.

**Activation:** Hold **Shift** + **Right-Click** while looking **upward** (camera pitched more than 45 degrees up).

**Effect:**
- The player is launched approximately 15 blocks upward.
- Fall damage is **automatically cancelled**.
- The player is immune to knockback while airborne.
- Holding **Shift** upon landing unleashes a massive Ground Slam.

**Cooldown:** Tracked per-material. Displayed in the HUD as the **"S" bar**.
[/EN]
[ES]
# WarHammer

Arma cuerpo a cuerpo que aplica efectos de Aturdimiento y daño en área.

## Golpe Crítico — Aturdimiento y Ground Slam

Asestar un **golpe crítico** (atacar mientras se cae) activa dos efectos:

**1. Aturdimiento (Stun)**
El objetivo primario recibe el efecto `lethalweaponry:stun`:
- La velocidad de movimiento se reduce a cero.
- El movimiento horizontal y el salto quedan bloqueados (la gravedad aplica).
- La ruta de navegación y el objetivo de ataque de los mobs se eliminan.
- Los jugadores no pueden mover la cámara.
- La rotación del objetivo queda bloqueada en el servidor.
- **Nota:** La duración total del efecto de Aturdimiento se reduce en un 50% al aplicarse a jugadores.

**2. Ground Slam (AoE)**
Una onda de choque se expande desde el objetivo primario:
- Las entidades dentro del radio reciben daño y un aturdimiento menor.
- Aparecen partículas de bloques rotos según el bloque bajo el impacto.
- El radio, el daño y la duración del aturdimiento escalan con la distancia de caída.

## Cancelación Nativa de Caída (Sneak Slam)
Mantener presionado **Shift (Sneak)** al aterrizar de cualquier caída portando un WarHammer:
- **Anula por completo el daño por caída**.
- Desata automáticamente un Ground Slam centrado en tu posición, escalando en potencia con la distancia caída.

## Skybreaker (Habilidad Activa)

La habilidad **Skybreaker** lanza al jugador hacia arriba.

**Activación:** Mantener **Shift** + **Clic Derecho** mirando **hacia arriba** (cámara inclinada más de 45 grados).

**Efecto:**
- El jugador es lanzado aproximadamente 15 bloques hacia arriba.
- El daño por caída se **cancela automáticamente**.
- El jugador es inmune al empuje (knockback) mientras está en el aire.
- Si mantienes **Shift** al aterrizar, desata un Ground Slam masivo.

**Enfriamiento (Cooldown):** Se rastrea por material. Se muestra en el HUD como la **barra "S"**.
[/ES]
