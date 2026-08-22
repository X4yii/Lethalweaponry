# Referencia de Configuración: LethalWeaponry

Los archivos de configuración se encuentran en:

```text
config/lethalweaponry/
```

---

## Archivos de Configuración

| Archivo | Ámbito | Propósito |
| --- | --- | --- |
| `items.json` | Balance | Estadísticas de armas (daño, velocidad, durabilidad) y valores base de habilidades. |
| `server.json` | Servidor | Toggles de mecánicas y multiplicadores globales. |
| `client.json` | Cliente | Partículas, idioma y advertencias de la interfaz. |
| `enchants.json` | Balance | Configuraciones de encantamientos exclusivos (daño, probabilidad, curación). |
| `hud.json` | Cliente | Posición dinámica de los elementos del HUD guardados por el Editor visual. |

---

## `items.json`

Contiene las propiedades de cada material organizadas por arma.

### Propiedades Comunes Base
*   **`baseDamage`** *(float)*: Daño base de ataque.
*   **`attackSpeed`** *(float)*: Velocidad de ataque.
*   **`durability`** *(int)*: Durabilidad máxima.
*   **`skillCooldownSeconds`** *(float)*: Cooldown principal en segundos.

### Propiedades Específicas
Las armas tienen subcategorías específicas (ej. `warhammer.abilities`, `katana.bleeding`, `scythe.scythe`, `chainblade.chainblade`) que controlan duración de efectos, radios de ataque, fuerza de tracción y daño escalable de cada habilidad.

---

## `enchants.json`

Controla el balance numérico de los cuatro encantamientos del mod.

*   **`devolutionChance`** *(float)*: Probabilidad (0.0 a 1.0) de restar un punto adicional pasivamente.
*   **`devolutionPointsL1/L2/L3`** *(int)*: Puntos de adaptación deducidos por nivel.
*   **`hemophiliaDamagePercent`** *(float)*: Porcentaje de vida máxima infligida como daño.
*   **`hemophiliaBossModifier`** *(float)*: Limitador de daño para entidades jefes.
*   **`soulHarvestChanceL1/L2/L3`** *(float)*: Probabilidad de spawn de orbes curativos por nivel.
*   **`soulHarvestMinHeal` / `soulHarvestMaxHeal`** *(float)*: Porcentaje mínimo y máximo de curación.
*   **`severanceDuration`** *(float)*: Tiempo en segundos de la reducción de armadura.

---

## `server.json`

Opciones lógicas y multiplicadores del servidor.

### `warhammer`
*   **`stunDurationMultiplier`** *(float, defecto: 1.0)*: Multiplicador de duración del aturdimiento.
*   **`enableAOE`** / **`enableStun`** *(boolean)*: Toggles de mecánicas principales.

### `katana`
*   **`bleedingDamageMultiplier`** / **`bleedingDurationMultiplier`** *(float)*: Ajustan el sangrado.
*   **`bloodPactRangeMultiplier`** / **`bloodPactDrainMultiplier`** *(float)*: Ajustan el alcance y robo de vida.
*   **`enableBleeding`** / **`enableBloodPact`** *(boolean)*: Toggles de mecánicas.
*   **`enableSRPBypass`** *(boolean)*: Omite adaptaciones SRP si está activo.

### `chainblade`
*   **`chainBladeEnableJumpHit`** *(boolean)*: Habilita el ataque en salto doble.

---

## `client.json`

### `aoeParticles` y `combatVisuals`
Permiten deshabilitar (`false`) o modificar la cantidad y densidad (`Multiplier`) de las partículas de Ground Slam, hilos de sangre y salpicaduras para optimizar rendimiento.

### `ui`
*   **`showDevWarning`** *(boolean)*: Habilita alertas emergentes experimentales.
*   **`showGuideButton`** *(boolean)*: Muestra el botón de guía en el menú principal.
*   **`language`** *(string)*: Idioma de la interfaz gráfica del mod (`"es"` o `"en"`).

---

## `hud.json`

Generado automáticamente al usar el **HUD Editor** dentro del juego. Almacena las coordenadas `X` e `Y` absolutas de los tres paneles principales (`cooldowns`, `crosshair_cooldowns` y `blood_pact`). No se recomienda editar este archivo manualmente; en su lugar, utiliza la interfaz interactiva.
