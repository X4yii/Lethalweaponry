# LethalWeaponry — Guía de Usuario

**Versión:** r1.0b7 | Minecraft Forge 1.12.2

LethalWeaponry añade cuatro tipos de armas especializadas a Minecraft, cada una con mecánicas de combate únicas, efectos de estado, una estación de forja exclusiva y parámetros completamente configurables.

---

## Primeros Pasos

### La Lethal Forge (Forja Letal)

Ninguna de las armas del mod puede fabricarse en una Mesa de Crafteo convencional. Todas requieren la **Lethal Forge**, la estación de forja mística exclusiva del mod.

**Propiedades del Bloque:**
- **Dureza:** 15.0F | **Resistencia a Explosiones:** 1200.0F
- **Herramienta requerida:** Pico de Hierro o superior (`HarvestLevel: 2`).
- **Sonido:** Piedra (`SoundType.STONE`).
- **Hitbox 3D:** Geometría física y apuntado (RayTrace) dinámicos que coinciden exactamente con los pilares y huecos del modelo 3D.

**Receta en Mesa de Trabajo:**
- **Fila Superior:** `[Vacío]` `[1 Bloque de Hierro]` `[Vacío]`
- **Fila Central:** `[1 Obsidiana]` `[1 Cubo de Lava]` `[1 Obsidiana]`
- **Fila Inferior:** `[1 Obsidiana]` `[1 Mesa de Crafteo]` `[1 Obsidiana]`

Al interactuar con la Lethal Forge se abre su interfaz:
- Las **pestañas laterales** permiten alternar entre WarHammer, Katana, Scythe y Chain Blade.
- El **selector superior** permite elegir el material deseado (Madera, Piedra, Hierro, Oro, Diamante).
- La lista de ingredientes se actualiza dinámicamente. Al tener todos los ingredientes en el inventario, haz clic en **Forjar**.
- La interfaz preselecciona automáticamente el mejor material encontrado en tu inventario.

**Integración con JEI:** Todas las recetas de la Lethal Forge son visibles en Just Enough Items bajo la categoría **Lethal Forge**.

---

## WarHammer (Martillo de Guerra)

Arma pesada de control de masas diseñada para aturdir e infligir daño en área.

### Golpe Crítico — Aturdimiento + Ground Slam

Asestar un **golpe crítico** (atacar mientras se cae) activa dos efectos:

**1. Aturdimiento (Stun)**
El objetivo primario recibe el efecto `lethalweaponry:stun`:
- La velocidad de movimiento se reduce a cero.
- El movimiento horizontal y el salto quedan completamente bloqueados (la gravedad sigue aplicando).
- La IA de navegación y el objetivo de ataque de los mobs se eliminan.
- Los jugadores bajo el efecto de aturdimiento no pueden mover la cámara.
- La rotación del objetivo queda bloqueada en el servidor para evitar desincronización visual.
- **Nota:** La duración total del efecto de Aturdimiento se reduce en un 50% al aplicarse a jugadores.

**2. Ground Slam (Área de Efecto)**
Una onda de choque se expande desde el objetivo primario:
- Todas las entidades dentro del radio configurado reciben daño y un aturdimiento secundario más corto.
- Partículas de bloques rotos aparecen en función del bloque bajo el punto de impacto.
- El radio, el daño y la duración del aturdimiento escalan con la distancia de caída si el jugador estaba en el aire.

### Cancelación Nativa de Caída (Sneak Slam)
Si caes desde cualquier altura sosteniendo un WarHammer y mantienes presionado **Shift (Sneak)** al tocar el suelo:
- El daño por caída se **anula por completo**.
- Se ejecuta automáticamente un Ground Slam de área centrado en tu posición, escalando en potencia según la altura desde la que caíste.

### Skybreaker (Habilidad Activa)

**Activación:** Mantener **Shift** + **Clic Derecho** mirando **hacia arriba** (cámara inclinada más de 45° hacia arriba).

**Efecto:**
- El jugador es lanzado aproximadamente 15 bloques hacia arriba con impulso direccional.
- El daño por caída de este lanzamiento se **cancela automáticamente**.
- Mientras la inmunidad está activa en el aire, el jugador es inmune al empuje (knockback).
- Si mantienes **Shift** al aterrizar, desatas un Ground Slam masivo en el punto de impacto.

**Enfriamiento (Cooldown):** Se rastrea por material en el NBT del ítem. Se muestra en el HUD como la **barra "S"**.

---

## Katana

Espada de daño sostenido que acumula pilas de sangrado y permite el control de entidades mediante el sistema BloodPact.

### Sangrado (Bleeding)

**Aplicación:**
- **Cualquier impacto exitoso** (normal, crítico, sprint o barrido) aplica Sangrado de inmediato.
- Las aplicaciones sucesivas incrementan el nivel de pila, hasta el máximo configurado.

**Comportamiento:**
- Inflige daño periódico de tipo **mágico** (ignora la armadura).
- Los niveles de pila más altos hacen ticks **más rápido** pero decaen más rápidamente.

**Visual:** Partículas de sangre aparecen en el objetivo con cada tick de daño. El nivel de sangrado se sincroniza con los jugadores cercanos.

### Locura y BloodPact (Habilidad Activa)

El BloodPact crea un vínculo sobrenatural entre el portador y los enemigos cercanos.

**Activación:** Al hacer **Clic Derecho** sobre un enemigo con la Katana.

**Qué ocurre al activarlo:**
- El enemigo objetivo y hasta 2 enemigos cercanos adicionales quedan **vinculados**.
- Un temporizador (Reloj de Sangre circular) comienza a contar hacia atrás.
- **Penalización:** Recibir daño de un enemigo vinculado reduce la duración del pacto en 10 segundos (o 4 segundos si es un parásito de Scape and Run).

**Efectos pasivos mientras está activo:**

| Efecto | Detalles |
|---|---|
| Robo de vida | Un porcentaje del daño infligido a objetivos vinculados se convierte en curación |
| Mejoras de Atributo | Aumento en Velocidad de Movimiento y Velocidad de Ataque basado en Locura |
| Partículas | Partículas de sangre orbitan tanto al jugador como al enemigo |

### Fatality
Golpear a un enemigo vinculado durante un BloodPact desata un remate devastador:
- Consume el daño acumulado en un impacto masivo.
- Cura al jugador un 50% del daño infligido.
- Termina el pacto instantáneamente y limpia todas las partículas.

### Blood Burst
Si el tiempo del pacto expira antes de realizar un Fatality, el daño acumulado detona en una explosión periódica de sangre.

### Barrido AoE Mejorado (Sweep)
Los ataques de barrido normales (cleave) de la Katana infligen el **100% (1x)** de tu daño base a todos los objetivos secundarios y les aplica Sangrado.

### Compatibilidad con SRP
Por defecto, todo el daño de la Katana ignora las adaptaciones de Scape and Run Parasites. Configurable en `server.json`.

---

## Scythe (Guadaña)

Arma de corte en área y ejecución potenciada por la acumulación de Esencia y proyectiles de corte frontal.

### Scythe Slash (Onda de Corte)
- **Mecánica:** Al atacar con el cooldown de golpe completo (`>= 0.9F`), se proyecta una onda horizontal física (`EntityScytheSlash`) frente al jugador.
- **Área:** Corta a todos los enemigos en un arco frontal de 4 bloques de ancho, infligiendo el daño completo del arma.

### Esencia y Lentitud
- **Lentitud:** Cada impacto con la guadaña aplica Lentitud al enemigo según el material (`slownessDurationTicks`, `slownessLevel`).
- **Orbes de Esencia (`EntityEssenceOrb`):** Asesinar a un enemigo hace brotar orbes de esencia luminosos que flotan y son absorbidos por el jugador al acercarse, llenando el medidor de Esencia del arma (`maxEssence`).
- **Knockback Reducido:** Las guadañas cuentan con un modificador de empuje reducido (`knockbackMultiplier`) para mantener a las víctimas agrupadas en el rango de corte.

### E-Dash y Ejecución Instantánea (Habilidad Activa)
**Activación:** Mantener **Shift** + **Clic Derecho** con la barra de Esencia al máximo (`maxEssence`).
- **Impulso:** Proyecta al jugador a gran velocidad hacia adelante, consumiendo toda la Esencia.
- **Ejecución Instantánea:** Todo enemigo en la trayectoria con vida en o por debajo del umbral crítico (`executeThreshold`, ej. 35%) es **ejecutado al instante**, recibiendo daño absoluto que ignora armaduras y resistencias.
- **Daño + Sangrado:** Enemigos por encima del umbral reciben daño masivo multiplicado (`eDashDamageMultiplier`) y sufren un fuerte efecto de Sangrado.

---

## Chain Blade (Cuchilla de Cadena)

Arma híbrida diseñada para Combate Dual simultáneo, lanzamientos con físicas de cadenas 3D y movilidad táctica.

### Combate Dual Fluido
- **Clic Izquierdo:** Ataque cuerpo a cuerpo. Si el enfriamiento está listo, lanza la cuchilla de la mano principal.
- **Clic Derecho:** Lanza la cuchilla de la mano secundaria (offhand) de forma totalmente independiente sin interrumpir la mano principal.

### Lanzamiento y Físicas 3D
- **Proyectil Físico:** La hoja vuela hacia el cursor con auto-aim suave (`EntityChainBlade`).
- **Alcance Dinámico (`reach`):** La distancia máxima de vuelo del proyectil está gobernada por la propiedad `reach` de cada material en la configuración.
- **Tether 3D:** Un cordón físico con cálculos de curva catenaria conecta tu mano con la hoja voladora en tiempo real.
- **Gancho y Latigazo:** El proyectil engancha al objetivo, lo suspende brevemente y lo jala hacia ti aplicando cargas de Sangrado. Las cuchillas en retorno dañan a cualquier enemigo en su trayectoria.
- **Modelo Dinámico:** Al lanzar el arma, el modelo en tu mano cambia a un mango de madera hasta que la cuchilla regresa.

### Jump Hit (Habilidad Activa)
**Activación:** Mantener **Shift** + **Clic Derecho** mientras empuñas dos Cuchillas.
- **Doble Lanzamiento:** Dispara simultáneamente ambas cuchillas hacia el cursor.
- **Impacto y Salto:** Al clavar la cuchilla principal en un enemigo, el jugador salta automáticamente **5 bloques de altura** (`motionY ~ 0.9`).
- **Arrastre Descendente:** El enemigo es arrastrado ferozmente hacia el jugador con una fuerza vertical hacia abajo (`-1.5 Y`), haciendo que pase volando por debajo de tus pies mientras estás en el aire.
- **Daño x2 Inmediato:** Inflige el doble de daño (`damageMultiplier`) en el momento exacto del impacto.
- **Aturdimiento (Stun) Retardado:** Tras 20 ticks (1 segundo) de tensión y arrastre, la cuchilla inyecta el efecto de Aturdimiento (`lethalweaponry:stun`) y ambas cuchillas regresan a tus manos.

### Pasivas de Doble Empuñadura (Dual Wielding)
- **Resolución Óptima de Buffs (`getBestDualWieldStats`):** Empuñar dos cuchillas (incluso de materiales diferentes) aplica el valor más alto entre ambas manos para todas las estadísticas (`lateralSpeedBonus`, `jumpHeightBonus`, `reach`, etc.).
- **Velocidad Lateral:** Aumenta pasivamente tu velocidad de desplazamiento lateral al esquivar (`lateralSpeedBonus`).
- **Impulso de Salto:** Aumenta pasivamente la altura del salto normal (`jumpHeightBonus`).
- **Inmunidad Aérea a Ataques Terrestres:** Estando en el aire, los ataques cuerpo a cuerpo de atacantes situados por debajo de tus pies son cancelados por completo.
- **Cooldowns en la Cruceta:** Indicadores animados a los lados de la mira central muestran el enfriamiento independiente de cada mano.

---

## HUD

Al sostener un WarHammer, Katana, Scythe o Chain Blade, aparece una interfaz superpuesta en pantalla.

### Indicadores de Cooldown
Cada indicador es un panel de ícono de 24×24 que muestra el arma sostenida:
- **(sin etiqueta)** (Oscuro): Cooldown de ataque vanilla estándar.
- **P** (Rojo): Cooldown de habilidad crítica / Ground Slam.
- **S** (Azul): Cooldown del salto Skybreaker.

### Cooldown de Cuchillas (Crosshair)
Al equipar Cuchillas de Cadena, aparecen íconos animados a los lados de la **cruceta central** mostrando el enfriamiento independiente de cada mano.

### HUD del BloodPact (Katana)
Muestra el nivel de Locura (0–100) y el Reloj de Sangre radial indicando la duración restante del pacto.

---

## Configuración

Los archivos se encuentran en `config/lethalweaponry/`:
- **`items.json`:** Estadísticas de armas por material (WarHammer, Katana, Scythe, Chain Blade).
- **`server.json`:** Toggles lógicos del servidor y multiplicadores globales.
- **`client.json`:** Partículas, posición del HUD (`0` a `5`), idioma (`es`/`en`) y alertas.
