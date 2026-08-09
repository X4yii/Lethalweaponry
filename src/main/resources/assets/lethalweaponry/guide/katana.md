[EN]
# Katana

Melee weapon that applies Bleeding effects and utilizes the Blood Pact system.

## Bleeding

**Application:**
- **Any successful hit** applies Bleeding.
- Successive hits increase the stack level, up to the configured maximum.

**Behavior:**
- Deals periodic **magic damage** (ignores armor).
- Higher stack levels tick **faster** but decay more rapidly.
- Visual blood particles appear on the target.

## Blood Pact & Madness

**Activation:**
- Activated by **Right-Clicking** an enemy. 
- A radial clock appears on the HUD indicating the remaining duration (max 100 seconds).

**Madness Meter (0-100):**
- While active, the Madness bar charges by **10 points** per hit on a linked enemy.
- Madness determines the outcome of the Fatality mechanic.

**Time Management:**
- **Bonus:** Landing a fully charged attack (90%+) adds **2 seconds** to the duration.
- **Penalty:** Taking damage from a linked enemy subtracts **10 seconds**.

**Passive Effects:**
- **Blood Particles:** Orbit the player and linked enemies.
- **Phantom Sweeps:** Missing an attack with a fully charged weapon (90%+) unleashes a frontal sweep hitting entities within a 3.7-block radius with base damage and knockback.

## Fatality & Blood Burst

Damage dealt to linked targets is accumulated internally.

- **Blood Burst:** Every **10 seconds** during the pact, accumulated damage detonates automatically, damaging linked enemies and healing the player slightly.
- **Fatality:** Right-Clicking a linked enemy consumes accumulated damage and deactivates the pact.
  - **Madness >= 60:** Deals **1.5x** accumulated damage, heals the player for **50%** of damage dealt, applies "Torn" effect to the enemy.
  - **Madness < 60:** Deals standard accumulated damage, applies a 1-second "Stun" to the player.

## AoE Sweep

Katana sweep attacks:
- Deal **100% of base damage** to secondary targets.
- Apply Bleeding to all targets hit.

## SRP Compatibility

- **KatanaIgnoresAdaptation:** By default, all Katana damage (basic attacks, sweeps, and Bleeding) is dealt using a special absolute damage type that ignores Scape and Run Parasites adaptations. This can be disabled in the Server Configuration.
- **Blood Pact Penalty:** Taking damage from a linked SRP Parasite reduces the Blood Pact duration by only 4 seconds (instead of 10 seconds).
[/EN]
[ES]
# Katana

Arma cuerpo a cuerpo que aplica efectos de Sangrado y utiliza el sistema Blood Pact.

## Sangrado (Bleeding)

**Aplicación:**
- **Cualquier impacto exitoso** aplica Sangrado.
- Los golpes sucesivos incrementan el nivel de acumulación, hasta el máximo configurado.

**Comportamiento:**
- Inflige daño periódico de tipo **mágico** (ignora armadura).
- Los niveles más altos hacen ticks **más rápido** pero decaen más rápidamente.
- Genera partículas de sangre en el objetivo.

## Blood Pact y Locura (Madness)

**Activación:**
- Se activa al hacer **Clic Derecho** sobre un enemigo.
- Un reloj circular en el HUD indica el tiempo restante (máximo 100 segundos).

**Medidor de Locura (0-100):**
- Durante el pacto, la barra de Locura se carga en **10 puntos** por cada golpe a un enemigo vinculado.
- La Locura determina el resultado de la mecánica Fatality.

**Gestión del Tiempo:**
- **Bonificación:** Acertar un ataque completamente cargado (90%+) añade **2 segundos** a la duración.
- **Penalización:** Recibir daño de un enemigo vinculado resta **10 segundos**.

**Efectos Pasivos:**
- **Partículas:** Orbitan al jugador y a los enemigos vinculados.
- **Barridos Fantasma:** Fallar un ataque con el arma cargada (90%+) desata un barrido frontal que impacta entidades en un radio de 3.7 bloques, aplicando daño base y retroceso.

## Fatality y Blood Burst

El daño infligido a objetivos vinculados se acumula internamente.

- **Blood Burst:** Cada **10 segundos** durante el pacto, el daño acumulado detona automáticamente, dañando a los enemigos vinculados y curando levemente al jugador.
- **Fatality:** Hacer Clic Derecho sobre un enemigo vinculado consume el daño acumulado y desactiva el pacto.
  - **Locura >= 60:** Inflige **1.5x** del daño acumulado, cura al jugador un **50%** del daño causado, aplica "Torn" (Desgarro) al enemigo.
  - **Locura < 60:** Inflige el daño acumulado estándar y aplica Aturdimiento ("Stun") de 1 segundo al jugador.

## Barrido AoE

Ataques de barrido de la Katana:
- Infligen **100% del daño base** a los objetivos secundarios.
- Aplican Sangrado a todos los objetivos alcanzados.

## Compatibilidad con SRP

- **KatanaIgnoresAdaptation:** Por defecto, todo el daño de la Katana (ataques básicos, barridos y Sangrado) se aplica usando un tipo especial de daño absoluto que ignora las adaptaciones de Scape and Run Parasites. Esto puede deshabilitarse en la Configuración del Servidor.
- **Penalización del Blood Pact:** Recibir daño de un parásito SRP vinculado reduce la duración del Blood Pact en solo 4 segundos (en lugar de 10 segundos).
[/ES]
