# Referencia de Configuración: LethalWeaponry

Los archivos de configuración se encuentran en:

```text
config/lethalweaponry/
```

---

## Archivos de Configuración

| Archivo | Ámbito | Propósito |
| --- | --- | --- |
| `items.json` | Balance | Estadísticas de armas (daño, velocidad, durabilidad) y valores base por material para WarHammer, Katana, Scythe y Chain Blade. |
| `server.json` | Servidor | Toggles de mecánicas y multiplicadores globales de juego. |
| `client.json` | Cliente | Partículas, posición de la interfaz de HUD, idioma y advertencias. |

---

## `items.json`

Contiene las propiedades de cada material (`wood`, `stone`, `iron`, `gold`, `diamond`) organizadas por tipo de arma.

### Propiedades Comunes Base
*   **`baseDamage`** *(float)*: Daño base de ataque del arma.
*   **`attackSpeed`** *(float)*: Velocidad de ataque.
*   **`durability`** *(int)*: Durabilidad máxima.
*   **`skillCooldownSeconds`** *(float)*: Cooldown de la habilidad principal.

### Propiedades de `warhammer`
*   **`abilities`**:
    *   **`stunDurationSeconds`** *(float)*: Duración del aturdimiento principal.
    *   **`stunAmplifier`** *(int)*: Nivel del efecto del aturdimiento principal.
    *   **`aoeRadius`** *(float)*: Radio del golpe terrestre (Ground Slam).
    *   **`aoeDamage`** *(float)*: Daño del golpe terrestre.
    *   **`aoeStunDurationSeconds`** *(float)*: Duración del aturdimiento secundario.
    *   **`aoeStunAmplifier`** *(int)*: Nivel del aturdimiento secundario.

### Propiedades de `katana`
*   **`bleeding`**:
    *   **`maxLevels`** *(int)*: Límite máximo de stacks de sangrado.
    *   **`baseDurationSeconds`** *(float)*: Duración de los stacks.
    *   **`damagePerLevel`** *(float)*: Daño periódico por nivel de sangrado.
    *   **`tickIntervalSeconds`** *(float)*: Intervalo en segundos entre daños de sangrado.
    *   **`decaySeconds`** *(float)*: Duración del decaimiento de stacks.
*   **`bloodPact`**:
    *   **`range`** *(float)*: Rango máximo para iniciar el enlace del pacto.
    *   **`drainPercent`** *(float)*: Porcentaje del daño convertido a curación (0.0 a 1.0).
    *   **`tetherBreakDistance`** *(float)*: Distancia de ruptura del enlace.
    *   **`maxTargets`** *(int)*: Límite de objetivos enlazados (máximo 3).
    *   **`fieldRadius`** *(float)*: Radio del campo de repulsión.
    *   **`repulsionForce`** *(float)*: Fuerza física de repulsión.
    *   **`attractionForce`** *(float)*: Fuerza de atracción física.
    *   **`baseDurationSeconds`** *(float)*: Duración base del pacto.
    *   **`hitBonusSeconds`** *(float)*: Tiempo añadido al pacto tras un golpe.
    *   **`damagePenaltySeconds`** *(float)*: Tiempo descontado del pacto al recibir daño de un pactado.
    *   **`aoeAttackSize`** *(float)*: Tamaño de la caja de colisión AABB para barrido frontal.
    *   **`fatalityMultiplier`** *(float)*: Multiplicador de daño para el remate Fatality exitoso.

### Propiedades de `scythe`
*   **`scythe`**:
    *   **`maxEssence`** *(int)*: Capacidad máxima de esencia.
    *   **`essencePerKill`** *(int)*: Esencia otorgada por asesinato.
    *   **`essencePerHit`** *(int)*: Esencia otorgada por golpe.
    *   **`executeThreshold`** *(float)*: Umbral de vida para ejecución instantánea (ej. `0.35` = 35% de vida).
    *   **`slownessDurationTicks`** *(int)*: Duración de la lentitud aplicada por impacto.
    *   **`slownessLevel`** *(int)*: Nivel del efecto de lentitud.

### Propiedades de `chainblade`
*   **`chainblade`**:
    *   **`reach`** *(float)*: Alcance máximo en bloques del proyectil arrojadizo antes de regresar.
    *   **`pullForce`** *(float)*: Fuerza de atracción física aplicada al enganchar entidades.
    *   **`jumpHeightBonus`** *(float)*: Bonificación de altura de salto al portar dos cuchillas.
    *   **`stunDurationTicks`** *(int)*: Duración del aturdimiento aplicado durante la habilidad Jump Hit.
    *   **`damageMultiplier`** *(float)*: Multiplicador de daño en el impacto del Jump Hit.
    *   **`lateralSpeedBonus`** *(float)*: Multiplicador de velocidad de movimiento lateral (strafe).

---

## `server.json`

Opciones lógicas y multiplicadores sincronizados a nivel de servidor.

### `warhammer`
*   **`stunDurationMultiplier`** *(float, defecto: 1.0)*: Multiplicador de duración del aturdimiento.
*   **`enableAOE`** *(boolean, defecto: true)*: Activa o desactiva el impacto terrestre.
*   **`enableStun`** *(boolean, defecto: true)*: Activa o desactiva el efecto de aturdimiento.
*   **`serverAoeParticleSyncDistance`** *(double, defecto: 64.0)*: Rango de sincronización de partículas.

### `katana`
*   **`bleedingDamageMultiplier`** *(float, defecto: 1.0)*: Multiplica el daño por stack de sangrado.
*   **`bleedingDurationMultiplier`** *(float, defecto: 1.0)*: Multiplica la duración de los stacks de sangrado.
*   **`bloodPactRangeMultiplier`** *(float, defecto: 1.0)*: Multiplica el rango de enlace.
*   **`bloodPactDrainMultiplier`** *(float, defecto: 1.0)*: Multiplica el robo de vida.
*   **`enableBleeding`** *(boolean, defecto: true)*: Activa o desactiva el sangrado.
*   **`enableBloodPact`** *(boolean, defecto: true)*: Activa o desactiva el pacto de sangre.
*   **`enableSRPBypass`** *(boolean, defecto: true)*: Omite adaptaciones de parásitos de Scape and Run.

### `chainblade`
*   **`chainBladeEnableJumpHit`** *(boolean, defecto: true)*: Activa o desactiva la habilidad Jump Hit.

---

## `client.json`

Ajustes del lado del cliente para renderizado visual y HUD.

### `aoeParticles`
*   **`aoeEnabled`** *(boolean, defecto: true)*: Habilita partículas de Ground Slam.
*   **`aoeParticleCountMultiplier`** *(float, defecto: 1.0)*: Cantidad de partículas.
*   **`aoeParticleDensityMultiplier`** *(float, defecto: 1.0)*: Concentración de partículas.
*   **`aoeHeightMultiplier`** *(float, defecto: 1.0)*: Velocidad vertical de partículas.

### `combatVisuals`
*   **`bloodPactEnabled`** *(boolean, defecto: true)*: Activa los hilos visuales del pacto.
*   **`bloodPactParticleCount`** *(int, defecto: 5)*: Densidad de partículas de sangre orbitantes.
*   **`bleedingParticleEnabled`** *(boolean, defecto: true)*: Habilita salpicaduras de sangrado.

### `ui`
*   **`uiOverlayPosition`** *(int, defecto: 0)*: Posición de HUD (`0`: Abajo Derecha, `1`: Abajo Centro, `2`: Abajo Izquierda, `3`: Arriba Derecha, `4`: Arriba Izquierda, `5`: Oculto).
*   **`showDevWarning`** *(boolean, defecto: true)*: Habilita advertencias emergentes.
*   **`showGuideButton`** *(boolean, defecto: true)*: Muestra el botón "LW Guide" en el menú principal.
*   **`language`** *(string, defecto: "es")*: Idioma de las interfaces (`"es"` o `"en"`).
