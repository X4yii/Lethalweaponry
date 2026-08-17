[EN]
# Scythe

High-speed execution weapon powered by the Essence system and forward slash projectiles.

## Scythe Slash (Cleave Wave)

- **Mechanic:** Swinging with full attack cooldown launches a horizontal cutting wave projectile (`EntityScytheSlash`) directly in front of you.
- **Area of Effect:** Slices all entities within a 4-block wide forward arc, dealing full weapon attack damage.

## Essence & Slowness

- **Slowness:** Every hit applies Slowness to the target based on material stats (`slownessDurationTicks`, `slownessLevel`).
- **Essence Orbs:** Slaying an enemy spawns glowing Essence Orbs (`EntityEssenceOrb`) that float and gravitate toward you, charging the Scythe's Essence meter (up to `maxEssence`).

## E-Dash (Active Skill)

**Activation:** **Shift + Right Click** with full Essence (`maxEssence`).
- **Impulse:** Dashes the player forward at high speed, consuming all accumulated Essence.
- **Execution Threshold:** Any enemy caught in the dash with HP at or below the threshold (e.g. 35% HP) is **instantly executed**, taking absolute damage that bypasses armor and adaptations.
- **Heavy Bleed:** Enemies above the threshold take heavy multiplied damage and receive a severe Bleeding effect.
- **Controlled Knockback:** Scythes feature reduced knockback to keep victims clustered in your slicing path.
[/EN]
[ES]
# Scythe (Guadaña)

Arma de corte y ejecución potenciada por el sistema de Esencia y proyectiles de corte frontal.

## Scythe Slash (Onda de Corte)

- **Mecánica:** Atacar con el cooldown completo lanza una onda horizontal de corte (`EntityScytheSlash`) frente a ti.
- **Área de Efecto:** Rebana a todas las entidades en un arco frontal de 4 bloques de ancho, infligiendo el daño completo del arma.

## Esencia y Lentitud

- **Lentitud:** Cada impacto aplica el efecto de Lentitud a la víctima según el material (`slownessDurationTicks`, `slownessLevel`).
- **Orbes de Esencia:** Eliminar a un enemigo genera orbes de esencia flotantes (`EntityEssenceOrb`) que gravitan hacia ti al acercarte, cargando la barra de Esencia del arma (hasta `maxEssence`).

## E-Dash (Habilidad Activa)

**Activación:** **Shift + Clic Derecho** con la barra de Esencia llena (`maxEssence`).
- **Impulso:** Te proyecta hacia adelante a gran velocidad en la dirección de la mirada, consumiendo toda la Esencia.
- **Umbral de Ejecución:** Todo enemigo atrapado en la trayectoria cuya vida esté en o por debajo del umbral crítico (`executeThreshold`, ej. 35% de vida) es **ejecutado al instante**, sufriendo daño absoluto que ignora armaduras y adaptaciones.
- **Daño Pesado y Sangrado:** Enemigos por encima del umbral reciben daño masivo multiplicado y sufren un severo efecto de Sangrado.
- **Knockback Reducido:** Las guadañas reducen el empuje enemigo para mantener a los objetivos agrupados en tu rango de corte.
[/ES]
