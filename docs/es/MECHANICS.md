# Especificaciones Técnicas y Fórmulas

Detalle de ecuaciones, modificadores de atributos, físicas de impacto y estructura de red de **LethalWeaponry**.

---

## 1. Mecánica de Sangrado (Bleeding)

Se calcula en las entidades usando la Capability `IBleedingCapability`. El nivel del stack de sangrado ($L$) altera tres variables: daño por tick, duración y el intervalo entre ticks.

### Ecuación de Daño por Tick
$$\text{Daño} = \text{damagePerLevel} \times \left(0.5 + 0.25 \times (L - 1)\right)$$

### Duración y Decaimiento
Cuando `ticksUntilDecay` llega a cero, $L$ se reduce en 1 y se reinicia el temporizador:
$$\text{ticksUntilDecay} = \text{baseDuration} \times \max\left(0.4, \; 2.0 - (L - 1) \times 0.3\right)$$

### Intervalo entre Ticks de Daño
Controla la frecuencia con la que se aplica el daño del sangrado:
$$\text{ticksUntilDamage} = \max\left(5, \; \text{configTickInterval} \times \text{multiplier}\right)$$

Donde el multiplicador depende de:
*   **Nivel 1:** $\times 4.0$
*   **Nivel 2:** $\times 2.5$
*   **Nivel 3:** $\times 1.5$
*   **Nivel 4:** $\times 1.0$
*   **Nivel 5+:** $\max\left(0.5, \; 1.0 - (L - 4) \times 0.1\right)$ (mínimo $\times 0.5$ a nivel 9)

---

## 2. Mecánica de Aturdimiento (Stun)

Aplicado bajo la poción `lethalweaponry:stun`.

### Física e IA en Servidor
*   **Atributo:** Modificador en `SharedMonsterAttributes.MOVEMENT_SPEED` de $-100\%$ (Valor: `-1.0D`, Operación: `2`).
*   **Movimiento:** En `LivingUpdateEvent`, anula los vectores de movimiento:
    *   `motionX = 0.0D`, `motionZ = 0.0D`
    *   `motionY = \min(motionY, 0.0D)` (permite caídas de gravedad, anula saltos)
*   **IA de Mobs:** Ejecuta `living.getNavigator().clearPath()` y `living.setAttackTarget(null)`.
*   **Ángulos:** Los ángulos de rotación (`rotationYaw`, `rotationPitch`, etc.) se registran en el NBT y se fuerzan constantemente para evitar desincronización de red.

### Override de Ratón en Cliente
*   `StunMouseHelper` intercepta `mouseXYChange()` para forzar los deltas del ratón a `deltaX = 0` y `deltaY = 0` mientras el aturdimiento esté activo.

---

## 3. Mecánica de Pacto de Sangre (BloodPact)

Registrado en el jugador bajo la Capability `IBloodPactCapability`.

### Modificadores de Atributos según Locura ($M$, 0 a 100)
*   **Velocidad de Movimiento:** $\text{Bufo} = \left(\frac{M}{100.0}\right) \times 0.20$ (Operación: `2`, hasta $+20\%$).
*   **Velocidad de Ataque:** $\text{Bufo} = \left(\frac{M}{100.0}\right) \times 0.50$ (Operación: `2`, hasta $+50\%$).
*   **Rango de Ataque:** $+1.0D$ constante (Operación: `0`).

### Física del Campo de Sangre
*   **Atracción (Objetivos Pactados):**
    $$\Delta v = \text{attractionForce} \times \text{Normalize}(\vec{pos}_{\text{jugador}} - \vec{pos}_{\text{mob}})$$
*   **Repulsión (Enemigos no Pactados dentro del radio $R$):**
    $$\text{fuerza} = \left(\frac{R - \text{dist}}{R}\right) \times \text{repulsionForce}$$
    $$\Delta v_x = \text{fuerza} \times \frac{dx}{\text{dist}}, \quad \Delta v_z = \text{fuerza} \times \frac{dz}{\text{dist}}, \quad v_y = \max(v_y, 0.08D)$$

### Explosión Sanguínea (Burst)
$$\text{Daño Burst} = \frac{\text{accumulatedDamage}}{3.0}$$

---

## 4. Scythe Slash (Onda de Corte)

Proyectil físico (`EntityHitSlash`) generado por la **Scythe** y la **Katana** al atacar con enfriamiento máximo (`>= 0.9F`).

### Detección de Colisiones y Efectos
*   Crea una caja de colisión (`AxisAlignedBB`) frontal que escanea entidades vivas. Aplica daño completo equivalente al daño base del arma portadora.
*   Si el arma generadora es una Katana (`isKatana`), inyecta Sangrado a los objetivos procesados.

### Destrucción de Entorno
Escanea todos los bloques dentro del área de efecto de la onda. Si encuentra bloques frágiles (enredaderas, plantas, telarañas) o bloques con dureza equivalente a `0.0F` (instantánea), los destruye automáticamente.

---

## 5. Orbes de Esencia y E-Dash (Scythe)

### Orbes de Esencia (`EntityEssenceOrb`)
Generados en `onLivingDeath` de un objetivo asesinado con la Scythe. Son atraídos hacia el jugador a un radio de 8 bloques, otorgando esencia.

### E-Dash y Ejecución
Impulso direccional `motion = look * 2.0`. Otorga invulnerabilidad absoluta (`ICombatStateCapability`) por una cantidad de ticks configurable según el material.
Si $\text{saludActual} / \text{saludMax} \le \text{executeThreshold}$, aplica daño absoluto ignorando armaduras:
$$\text{Daño Ejecución} = \text{saludMax} \times 10.0$$
De lo contrario, aplica $\text{baseDamage} \times \text{eDashDamageMultiplier}$ e inyecta Sangrado.

---

## 6. Mecánica Chain Blade — Físicas 3D y Jump Hit

### Auto-Aim (Homing)
El proyectil ajusta su vector de dirección en tiempo real hacia el objetivo más centrado en la mira:
$$\vec{d}_{\text{nuevo}} = \text{Normalize}\left(\vec{d}_{\text{actual}} \times (1 - \alpha) + \vec{d}_{\text{target}} \times \alpha\right) \times |\vec{v}_{\text{actual}}|$$
Donde $\alpha = 0.40$ (fuerza de corrección homing).

### Alcance y Retorno
El proyectil retorna automáticamente si:
$$\text{distancia}^2(\text{jugador}, \text{proyectil}) \ge \text{reach}^2$$

### Jump Hit Physics
Al conectar el proyectil principal en un mob:
*   **Impulso del Jugador (Salto de 5 bloques):**
    $$v_y = \sqrt{0.16 \times (1.25 + \text{jumpHeightBonus})}$$
*   **Tracción Descendente del Mob:**
    $$\vec{v}_{\text{mob}} = \text{Normalize}(\vec{pos}_{\text{jugador}} - \vec{pos}_{\text{mob}}) \times 2.0, \quad v_{y,\text{mob}} = -1.5D$$
*   **Daño y Stun:** $\text{Daño} = \text{baseDamage} \times \text{damageMultiplier}$, Stun aplicado tras 20 ticks.

---

## 7. Lethal Forge — Geometría y RayTracing Dinámico

*   **Colisiones:** En el inicio (`static`), se parsean todas las cajas `from`/`to` del JSON `lethal_forge.json` escaladas a coordenadas `[0.0, 1.0]`.
*   **RayTrace:** `collisionRayTrace` itera cada `AxisAlignedBB` individual para devolver la intersección más cercana, permitiendo apuntar a través de los huecos vacíos del bloque.
