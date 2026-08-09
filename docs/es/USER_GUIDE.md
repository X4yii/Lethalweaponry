# LethalWeaponry — Guía de Usuario

**Versión:** r1.0b6 | Minecraft Forge 1.12.2

LethalWeaponry añade dos tipos de armas a Minecraft, cada una con mecánicas de combate específicas, efectos de estado, una estación de crafteo y parámetros configurables.

---

## Primeros Pasos

### La Hammer Forge

Ni el WarHammer ni la Katana pueden fabricarse en una Mesa de Crafteo estándar. Ambos requieren la **Hammer Forge**, una estación de crafteo exclusiva de este mod.

**Receta:**
- 1 Bloque de Hierro
- 2 Lingotes de Hierro
- 1 Mesa de Crafteo (centro)

Al interactuar con la Hammer Forge se abre su interfaz. Desde allí:
- Las **pestañas exteriores** permiten cambiar entre WarHammer y Katana.
- El **selector superior** permite elegir el material deseado (Madera, Piedra, Hierro, Oro, Diamante).
- La lista de ingredientes se actualiza dinámicamente. Hacer clic en **Forjar** cuando todos los materiales estén disponibles.
- La interfaz preselecciona automáticamente el mejor material encontrado en el inventario.

**Integración con JEI:** Todas las recetas de la Hammer Forge son visibles en Just Enough Items bajo la categoría Hammer Forge.

---

## WarHammer

Arma de control de masas diseñada para inmovilizar grupos de enemigos simultáneamente.

### Golpe Crítico — Aturdimiento + Ground Slam

Asestar un **golpe crítico** (atacar mientras se cae) activa dos efectos:

**1. Aturdimiento (Stun)**
El objetivo primario recibe el efecto `lethalweaponry:stun`:
- La velocidad de movimiento se reduce a cero.
- El movimiento horizontal y el salto quedan completamente bloqueados (la gravedad sigue aplicando).
- La ruta de navegación y el objetivo de ataque de los mobs se eliminan.
- Los jugadores bajo el efecto de aturdimiento no pueden mover la cámara.
- La rotación del objetivo queda bloqueada en el servidor para evitar desincronización visual.
- **Nota:** La duración total del efecto de Aturdimiento se reduce en un 50% al aplicarse a jugadores.

**2. Ground Slam (Área de Efecto)**
Una onda de choque se expande desde el objetivo primario:
- Todas las entidades dentro del radio configurado reciben daño.
- Los objetivos secundarios también reciben un efecto de Aturdimiento de menor duración.
- Partículas de bloques rotos aparecen en función del bloque bajo el punto de impacto.
- El radio, el daño y la duración del aturdimiento escalan con la distancia de caída si el jugador estaba en el aire.

### Skybreaker (Habilidad Activa)

El **Skybreaker** es la habilidad activa del WarHammer. Lanza al jugador hacia arriba y permite una caída potenciada.

**Activación:** Mantener **Shift** + **Clic Derecho** mirando **hacia arriba** (cámara inclinada más de 45° hacia arriba).

**Efecto:**
- El jugador es lanzado aproximadamente 15 bloques hacia arriba con impulso direccional desde el vector de visión.
- El daño por caída de este lanzamiento se **cancela automáticamente**.
- Mientras la inmunidad está activa en el aire, el jugador es inmune al empuje (knockback).

**Aterrizaje — Ground Slam:**
Si el jugador mantiene **Shift** al aterrizar tras un salto Skybreaker:
- Se activa un Ground Slam centrado en el **jugador** (no en un objetivo).
- El radio del slam, el daño y el aturdimiento escalan con la distancia caída.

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

El BloodPact es la habilidad principal de la Katana. Crea un vínculo sobrenatural entre el portador y los enemigos cercanos.

**Activación:** Automática al llenar el medidor de Locura (Madness) a 100.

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

Golpear a un enemigo vinculado con la sincronización perfecta (sweet spot) durante un BloodPact desata un ataque devastador.
- Consume toda tu Locura y daño acumulado en un solo impacto masivo.
- Te cura un 50% del daño infligido.
- Termina el pacto instantáneamente y limpia todas las partículas.

### Blood Burst

Si el tiempo del pacto expira antes de realizar un Fatality, el daño acumulado a lo largo del combate detona.
- Las partículas orbitales de sangre vuelan hacia el enemigo, explotando.
- Otorga una ligera curación al jugador si el objetivo muere por la explosión.

### Barrido AoE Mejorado (Sweep)

Mientras usas la Katana, los ataques de barrido normales (cleave) infligen el **100% (1x)** de tu daño base a todos los objetivos secundarios y además les aplica Sangrado.

### Habilidad Ping-Pong (Legado)

Mientras el BloodPact está activo, hacer Clic Derecho hacia un objetivo vinculado lo lanza. Al regresar, puedes golpearlo para aplicar daño extra.

### Compatibilidad con SRP

Por defecto, todo el daño de la Katana (ataques básicos, barridos y Sangrado) se aplica usando un tipo especial de daño absoluto que ignora las adaptaciones de Scape and Run Parasites. Esto puede deshabilitarse en la Configuración del Servidor.

---

## HUD

Al sostener un WarHammer o Katana, aparece una interfaz de usuario superpuesta en pantalla.

### Indicadores de Cooldown

Cada indicador es un panel de ícono de 24×24 que muestra el arma sostenida con una superposición de relleno:

| Indicador | Color | Significado |
|---|---|---|
| (sin etiqueta) | Oscuro | Cooldown de ataque vanilla (Minecraft estándar) |
| **P** | Rojo | Cooldown del Ground Slam / habilidad crítica |
| **S** | Azul | Cooldown del salto Skybreaker |

Un borde dorado reemplaza el borde oscuro cuando el cooldown está completamente cargado.

### HUD del BloodPact (solo Katana)

Mientras el BloodPact está activo, información adicional aparece cerca del panel de cooldown:
- **Locura** — nivel actual de Locura (0–100) debajo de la barra.
- **Reloj de Sangre** — Temporizador circular (radial) llenándose con sangre indicando duración restante.
- **Alerta de Ping-Pong** — Alert pulsante "¡GOLPEA!" durante esta fase de legado.

### Posición del HUD

La posición del HUD es configurable en `config/lethalweaponry/client.json`:

| Valor | Posición |
|---|---|
| `0` | Parte inferior derecha |
| `1` | Parte inferior central (sobre la barra de acceso rápido) |
| `2` | Parte inferior izquierda |
| `3` | Parte superior derecha |
| `4` | Parte superior izquierda |
| `5` | Oculto |

---

## Materiales

Ambos tipos de armas están disponibles en cinco materiales, cada uno con estadísticas base diferentes:

| Material | Nivel | Notas |
|---|---|---|
| Madera | 1 | Estadísticas más bajas, más fácil de obtener |
| Piedra | 2 | — |
| Hierro | 3 | Nivel estándar |
| Oro | 4 | Alta velocidad, baja durabilidad |
| Diamante | 5 | Estadísticas más altas |

Todas las estadísticas (daño, velocidad de ataque, durabilidad, cooldowns de habilidades, valores de sangrado, parámetros del BloodPact) son completamente configurables por material en `config/lethalweaponry/items.json`.

---

## Configuración

Los archivos de configuración se encuentran en `config/lethalweaponry/`. La pantalla de configuración en el juego es accesible desde la lista de mods o mediante el botón **Config** en la pantalla de Changelog. Pasar el ratón por encima de cualquier opción mostrará una descripción corta (tooltip) con información adicional.

### items.json
Estadísticas de armas y valores de habilidades por material. Ver la [Referencia de Configuración](CONFIGURATION.md) para la lista completa de parámetros.

### server.json
Toggles globales del servidor y multiplicadores:
- Habilitar/deshabilitar Aturdimiento, AoE, Sangrado y BloodPact de forma independiente.
- Activar o desactivar la omisión de adaptación SRP nativa de la Katana.
- Multiplicadores globales para daño, duración, rango y robo de vida.

### client.json
Ajustes visuales del cliente:
- Toggles de partículas y multiplicadores de densidad para los visuales de AoE, sangrado y BloodPact.
- Posición del overlay del HUD.
- Selección de idioma de la interfaz (`en` / `es`).
- Toggle del popup de aviso de desarrollador.

---

## Changelog y Guía en el juego

La pantalla de **LW Guide** es accesible desde el menú principal. Muestra las guías de cada arma para fácil referencia. El Changelog también sigue estando disponible bajo la carpeta de `docs/changelogs`.

Cuando hay una actualización disponible, aparece un badge en el pie de página. Hacer clic en él abre la página de descarga del mod.
