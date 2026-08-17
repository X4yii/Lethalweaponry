[EN]
# Chain Blade

Hybrid weapon designed for Dual Wielding, ranged tethered projectile combat, and 3D chain physics.

## Dual Throwing & Tether Physics

- **Left Click:** Standard melee hit. If off-cooldown, throws the mainhand blade.
- **Right Click:** Throws the offhand blade independently without interrupting mainhand attacks.
- **Homing & Reach:** Projectiles fly with smooth auto-aim toward your crosshair. Maximum flight distance is dynamically governed by the material's `reach` stat.
- **Hook & Whip:** Normal throws latch onto the target, lift them into brief suspension, then whip-pull them toward the player while applying Bleeding stacks.
- **Return Damage:** Retracting blades slice through any enemies in their return path.

## Jump Hit (Active Skill)

**Activation:** **Shift + Right Click** while Dual Wielding.
- Fires both blades simultaneously toward your crosshair.
- **Instant 2x Damage:** Main blade inflicts double damage (`damageMultiplier`) immediately upon hooking the target.
- **Airborne Leap:** Launches the player **5 blocks** into the air (`motionY ~ 0.9`).
- **Downforce Pulldown:** The hooked enemy is violently dragged toward you with downward force (`-1.5 Y`), flying directly beneath your feet while airborne.
- **Delayed Stun:** After 20 ticks (1 second) of pulling, the blades inject the Stun effect (`lethalweaponry:stun`) before returning.

## Dual Wielding Passives

- **Best Stat Scaling:** Equipping two blades (even of different tiers) resolves the maximum stat value (`getBestDualWieldStats`) between both hands.
- **Lateral Speed:** Passively increases sideways strafe movement speed (`lateralSpeedBonus`).
- **Jump Boost:** Passively increases regular jump height (`jumpHeightBonus`).
- **Airborne Ground Immunity:** While airborne, melee attacks from attackers positioned below your feet are completely negated.
- **Crosshair Cooldowns:** Animated meters directly flank the center crosshair displaying the independent cooldown of each hand.
[/EN]
[ES]
# Chain Blade (Cuchilla de Cadena)

Arma híbrida diseñada para Combate Dual, lanzamientos con físicas de cadenas 3D y movilidad táctica.

## Lanzamiento Dual y Físicas 3D

- **Clic Izquierdo:** Ataque cuerpo a cuerpo estándar. Si el enfriamiento está listo, lanza la cuchilla de la mano principal.
- **Clic Derecho:** Lanza la cuchilla de la mano secundaria (offhand) de forma totalmente independiente.
- **Auto-Aim y Alcance (`reach`):** Los proyectiles vuelan con auto-aim suave hacia el cursor. El alcance máximo de vuelo está gobernado por el `reach` de cada material en la configuración.
- **Gancho y Latigazo:** Los lanzamientos normales enganchan al enemigo, lo suspenden brevemente y luego lo jalan en arco hacia ti aplicando cargas de Sangrado.
- **Daño de Retorno:** Las cuchillas dañan a cualquier enemigo que atraviesen en su camino de regreso.

## Jump Hit (Habilidad Activa)

**Activación:** **Shift + Clic Derecho** mientras empuñas dos Cuchillas.
- Dispara simultáneamente ambas cuchillas hacia la posición de la cruceta.
- **Daño x2 Inmediato:** La cuchilla principal inflige el doble de daño (`damageMultiplier`) en el instante exacto del impacto.
- **Salto Aéreo:** Impulsa al jugador **5 bloques** hacia arriba en el aire (`motionY ~ 0.9`).
- **Arrastre Descendente:** El enemigo es arrastrado ferozmente hacia el jugador con impulso hacia abajo (`-1.5 Y`), pasando volando por debajo de tus pies.
- **Aturdimiento Retardado:** Tras 20 ticks (1 segundo) de tensión y arrastre, se le inyecta el efecto de Aturdimiento (`lethalweaponry:stun`) al objetivo antes de soltarlo.

## Pasivas de Doble Empuñadura (Dual Wielding)

- **Escalado de Mejores Atributos:** Empuñar dos cuchillas (incluso de materiales diferentes) aplica el valor más alto (`getBestDualWieldStats`) entre ambas manos.
- **Velocidad Lateral:** Aumenta pasivamente tu velocidad de desplazamiento lateral al esquivar (`lateralSpeedBonus`).
- **Impulso de Salto:** Aumenta pasivamente la altura de salto regular (`jumpHeightBonus`).
- **Inmunidad Aérea a Ataques Terrestres:** Estando en el aire, los ataques cuerpo a cuerpo de atacantes situados por debajo de tus pies son anulados por completo.
- **Cooldowns en la Cruceta:** Indicadores animados a los lados de la mira central muestran el enfriamiento independiente de cada mano.
[/ES]
