# LethalWeaponry — Project Index (PRIVATE)

**Version:** r1.0b7 | **Platform:** Minecraft Forge 1.12.2 | **ModID:** `lethalweaponry`

> Este archivo es privado y está excluido del repositorio vía `.gitignore`.

---

## Changelog
### r1.0b7
- **LethalForge (Anteriormente HammerForge):**
  - ID interno modificado a `lethal_forge`.
  - Nuevo modelo 3D avanzado y místico con texturas nativas 16x16 modularizadas en `textures/blocks/lethalforge/`.
  - Propiedades de bloque: Dureza 15.0F, Resistencia 1200.0F, Nivel de pico 2 (Hierro), Sonido de piedra (`SoundType.STONE`).
  - Hitbox física y detección de apuntado (RayTrace) 100% dinámicas generadas parseando `lethal_forge.json` en runtime, permitiendo ver e interactuar a través de los huecos del modelo.
  - Receta en Mesa de Crafteo actualizada: 1 Bloque de Hierro (arriba centro), 4 Obsidianas (esquinas y laterales), 1 Cubo de Lava (centro) y 1 Mesa de Crafteo (abajo centro).
  - Interfaces (`GuiLethalForge`), contenedores (`ContainerLethalForge`) y registros migrados completamente.
  - Se agregaron las recetas e integración en la interfaz y JEI para craftear Guadañas (Scythes) y Cuchillas de Cadena (ChainBlades).
  - Rebalanceadas las recetas de las ChainBlades: Requieren Obsidiana, Lingotes/Gemas, Hilos y Palos de madera.
- **Scythe (Guadañas):**
  - Proyectil de onda horizontal `EntityScytheSlash` proyectado al golpear con cooldown lleno (arco frontal de 4 bloques de daño completo).
  - Sistema de recolección de Esencia mediante orbes flotantes (`EntityEssenceOrb`) al derrotar enemigos y efecto de Lentitud por impacto.
  - Habilidad activa E-Dash (Shift + Clic Derecho con Esencia llena) para embestida rápida y Ejecución Instantánea de enemigos bajo el umbral de vida (`executeThreshold`).
  - Reducción de knockback para control de grupos.
- **WarHammer (Martillos de Guerra):**
  - El Ground Slam actúa de forma nativa como cancelador de daño por caída: presionar Shift (Sneak) en el aire anula el daño de caída y ejecuta el golpe de área, incluso sin tener la pasiva Skybreaker activa.
- **Chain Blade (Cuchillas de Cadena):**
  - Lectura dinámica del alcance (`reach`) por material en `EntityChainBlade`, controlando la distancia máxima de vuelo del proyectil.
  - Rediseño de la habilidad **Jump Hit** (Shift + Clic Derecho con doble cuchilla): dispara ambas cuchillas físicamente hacia el cursor. Al impactar a un enemigo, el jugador salta automáticamente 5 bloques, el objetivo es arrastrado violentamente hacia el jugador con trayectoria descendente (-1.5 Y) para pasar por debajo, recibe daño x2 (`damageMultiplier`) de inmediato y a los 20 ticks (1s) recibe Aturdimiento (Stun).
  - Sistema de selección dinámica del mejor valor de buff (`getBestDualWieldStats`) al portar dos cuchillas de distintos materiales (`jumpHeightBonus`, `lateralSpeedBonus`, `damageMultiplier`).
  - Bonificación de velocidad lateral (`lateralSpeedBonus`) conectada a las físicas de strafe del jugador.

---
## Estructura de Paquetes

```
com.x4yi.lethalweaponry
├── LethalWeaponry.java              # @Mod entry point; ciclo FML, guiFactory
├── abilities/                       # Habilidades y definiciones lógicas
├── block/
│   └── BlockLethalForge.java        # Bloque de la Lethal Forge (hitbox dinámica JSON, sonido piedra, harvest lvl 2)
├── capability/
│   ├── IBleedingCapability.java     # Interfaz + Provider + Storage del cap de Bleeding
│   ├── IBloodPactCapability.java    # Interfaz + Provider + Storage del cap de BloodPact
│   └── ICombatStateCapability.java  # Interfaz + Provider + Storage de estados de combate / inmunidad
├── client/
│   ├── gui/
│   │   ├── base/                    # GuiBaseScreen (animación de apertura, fondo)
│   │   ├── component/               # GuiButton, GuiComponent, GuiSlider, GuiToggle
│   │   ├── overlay/
│   │   │   ├── GuiSkillOverlay.java        # HUD de cooldowns + blood vignette + bloodpact
│   │   │   └── GuiChainBladeCooldown.java  # HUD de cooldowns en la cruceta (crosshair)
│   │   ├── util/
│   │   │   └── MarkdownRenderer.java# Renderizador de Markdown inline para GUIs
│   │   ├── ConfigSection.java       # Sección de configuración con sliders/toggles y tooltips
│   │   ├── DevWarningOverlay.java   # Popup de aviso dev (dismissable, no-game)
│   │   ├── GuiChangelogScreen.java  # Pantalla de changelog con sidebar de versiones
│   │   ├── GuiConfigScreen.java     # Pantalla de configuración en-game
│   │   ├── GuiFactory.java          # Forge guiFactory para mod options
│   │   ├── GuiGuideScreen.java      # Pantalla de guía en el juego (LW Guide)
│   │   └── GuiLethalForge.java      # GUI de la Lethal Forge (crafting station)
│   ├── input/                       # StunMouseHelper: override de MouseHelper en stun
│   ├── particle/
│   │   ├── AOEParticleSpawner.java  # Spawner cliente de partículas Ground Slam
│   │   ├── ParticleBlood.java       # Partícula de sangre (bleeding splash)
│   │   ├── ParticleBloodPact.java   # Partícula orbital del BloodPact
│   │   └── ParticleHammerAOE.java   # Partícula de debris del Ground Slam
│   ├── render/
│   │   ├── RenderChainBlade.java    # Renderer de proyectil Chain Blade y tether 3D
│   │   └── entity/                  # Renderers adicionales de entidades
│   └── resources/                   # Loaders de recursos cliente
├── command/                         # ConfigReloadCommand: /lethalweaponry reload
├── compat/
│   └── jei/
│       ├── HammerForgeRecipeCategory.java # Categoría JEI de la Lethal Forge
│       └── HammerJEIPlugin.java           # Plugin JEI: registro de categoría y recetas
├── config/
│   ├── BleedingConfig.java          # POJO: parámetros de bleeding por material
│   ├── BloodPactConfig.java         # POJO: parámetros de BloodPact por material
│   ├── ChainBladeConfig.java        # POJO + helper getBestDualWieldStats()
│   ├── ClientConfig.java            # Config de cliente (partículas, HUD, idioma)
│   ├── ConfigLoader.java            # Carga de configs base desde assets JSON
│   ├── ConfigManager.java           # Init/save de configs en disco (Gson)
│   ├── HammerMaterialData.java      # POJO: datos base de arma (daño, speed, durability)
│   ├── KatanaConfig.java            # Config de Katana por material
│   ├── ScytheConfig.java            # Config de Scythe por material
│   ├── ServerConfig.java            # Config de servidor (toggles globales, multipliers)
│   └── WarHammerConfig.java         # Config de WarHammer por material
├── crafting/
│   ├── HammerForgeRecipe.java       # Modelo de receta: ingredientes+conteo+resultado
│   └── HammerRecipeManager.java     # Registro de recetas de la Lethal Forge
├── effects/
│   ├── BleedingEffect.java          # Lógica de ticks del sangrado (decay, damage, sync)
│   ├── BloodPactEffect.java         # Lógica central del BloodPact (ticks, madness, burst)
│   ├── BloodPactNBTManager.java     # Serialización NBT del BloodPact
│   ├── BloodPactNetworkManager.java # Envío de paquetes de sincronización del BloodPact
│   └── BloodPactPhysicsManager.java # Repulsión y atracción de entidades
├── entity/
│   └── EntityChainBlade.java        # Proyectil arrojadizo de Cuchilla de Cadena con físicas y gancho
├── event/
│   ├── HammerClientHandler.java     # Eventos de render y movimiento en cliente
│   └── handler/
│       ├── ChainBladeCombatHandler.java # Lógica de salto, strafe lateral y caída con Chain Blades
│       ├── KatanaCombatHandler.java     # Lógica de combate, sangrado y sweep de Katanas
│       ├── ScytheCombatHandler.java     # Manejador de orbes de esencia y reducción de knockback
│       ├── SkybreakerCombatHandler.java # Lógica de salto Skybreaker y Ground Slam
│       └── StatusEffectHandler.java     # Manejador general de efectos de estado (Stun, Bleeding)
├── init/
│   ├── ModBlocks.java               # Registro de bloques (BlockLethalForge)
│   ├── ModCapabilities.java         # Register de IBleeding, IBloodPact, ICombatState
│   ├── ModCreativeTabs.java         # Tab creativo "Hammers Unbound"
│   ├── ModEntities.java             # Registro de entidades (EntityChainBlade, EntityScytheSlash, EntityEssenceOrb)
│   ├── ModItems.java                # Registro de 20 ítems (5×WarHammer, 5×Katana, 5×Scythe, 5×ChainBlade)
│   ├── ModPotions.java              # Registro del efecto "lethalweaponry:stun"
│   └── ModSounds.java               # Registro de sonidos (chain_throw, etc.)
├── inventory/
│   └── ContainerLethalForge.java    # Container de la Lethal Forge (slots de inventario)
├── item/
│   ├── base/
│   │   ├── HammerMaterialType.java  # Enum: WOOD, STONE, IRON, GOLD, DIAMOND
│   │   ├── ItemChainBladeBase.java  # Clase base para Cuchillas de Cadena
│   │   ├── ItemHammer.java          # Clase base para Martillos de Guerra
│   │   └── ItemScytheBase.java      # Clase base para Guadañas (gestión de Esencia NBT)
│   ├── chainblade/
│   │   └── ChainBladeItem.java      # Cuchilla de cadena: lanzamientos, Dual Wield, Jump Hit
│   ├── katana/
│   │   └── KatanaItem.java          # Katana: Bleeding, BloodPact, Fatality, Burst
│   ├── scythe/
│   │   └── ScytheItem.java          # Guadaña: Scythe Slash en swing, recolección de esencia, E-Dash ejecución
│   └── warhammer/
│       └── WarHammerItem.java       # WarHammer: stun/crit, AoE slam, Skybreaker leap
├── network/
│   ├── ModGuiHandler.java           # Abre GuiLethalForge desde server
│   ├── ModNetworkHandler.java       # SimpleNetworkWrapper init (canal "lethalweaponry")
│   ├── PacketAOEParticleSpawn.java  # S→C: spawn partículas Ground Slam
│   ├── PacketBleedingParticle.java  # S→C: spawn partículas de sangrado
│   ├── PacketBleedingSync.java      # S→C: sync nivel de bleeding al cliente
│   ├── PacketBloodPactSync.java     # S→C: sync estado completo del BloodPact
│   ├── PacketBloodPactVisual.java   # S→C: spawn partículas visuales del BloodPact
│   ├── PacketFatalityVisual.java    # S→C: Partículas de Fatality de la Katana
│   ├── PacketForgeHammer.java       # C→S: solicitud de crafteo en Lethal Forge
│   ├── PacketRequestSyncConfig.java # C→S: solicitar sync de config del servidor
│   ├── PacketScytheSlash.java       # C→S: notificar barrido de Scythe al servidor
│   ├── PacketSkybreaker.java        # C→S: activar salto Skybreaker
│   └── PacketSyncConfig.java        # S→C: sync de configs de todas las armas
├── potion/                          # PotionStun: lógica del efecto Stun
├── proxy/
│   ├── CommonProxy.java             # preInit/init/postInit server-side
│   └── ClientProxy.java             # preInit/init + registro de renderers, partículas, overlays
└── util/
    ├── RopePhysicsAPI.java          # Cálculo matemático de curvas catenarias para cuerdas/cadenas 3D
    ├── SRPDamageHelper.java         # EntityDamageSource adaptada para SRP (daño absoluto)
    └── UpdateChecker.java           # HTTP check de versión contra GitHub Releases API
```

---

## Sistemas

### Sistema de Configuración

**Archivos:** `config/lethalweaponry/{items,server,client}.json`
**Gestor:** `ConfigManager` (Gson, load/save en disco)
**Flujo de sync:** Al unirse un jugador, `PacketRequestSyncConfig` (C→S) solicita la config del servidor; el servidor responde con `PacketSyncConfig` (S→C) que rellena las configuraciones en el cliente.

Config en 3 capas:

| Scope | Clase | Archivo |
|---|---|---|
| Ítems (balance) | `WarHammerConfig`, `KatanaConfig`, `ScytheConfig`, `ChainBladeConfig` | `items.json` |
| Servidor (toggles) | `ServerConfig` | `server.json` |
| Cliente (visual/UI) | `ClientConfig` | `client.json` |

---

### Sistema de Capabilities

Tres capabilities personalizadas registradas en `ModCapabilities`:

| Capability | Carrier | Propósito |
|---|---|---|
| `IBleedingCapability` | Todas las entidades `LivingBase` | Almacena `BleedingEffect` con nivel, timers, config |
| `IBloodPactCapability` | Solo `EntityPlayer` | Almacena `BloodPactEffect` con estado activo, targets, madness, burst |
| `ICombatStateCapability` | Solo `EntityPlayer` | Almacena estados temporales de inmunidad (Skybreaker, caídas) |

---

### Sistema de Crafting — Lethal Forge

- **Bloque:** `BlockLethalForge` (`lethalweaponry:lethal_forge`).
  - Dureza: `15.0F`, Resistencia: `1200.0F`.
  - Nivel de recolección: Pico de Hierro (`harvestLevel = 2`).
  - Sonido: Piedra (`SoundType.STONE`).
  - Hitbox y RayTrace: Dinámicos basados en la geometría JSON del modelo (`lethal_forge.json`).
- **Receta de Crafteo (Mesa de Trabajo):**
  - Fila 1: `[ ] [Bloque de Hierro] [ ]`
  - Fila 2: `[Obsidiana] [Cubo de Lava] [Obsidiana]`
  - Fila 3: `[Obsidiana] [Mesa de Crafteo] [Obsidiana]`
- **Container y GUI:** `ContainerLethalForge` y `GuiLethalForge`.
- **Integración JEI:** `HammerJEIPlugin` registra la categoría `lethalweaponry.lethal_forge` con recetas para WarHammer, Katana, Scythe y Chain Blade.

---

### Sistema WarHammer

- **Golpe Crítico:** Aturdimiento primario (`lethalweaponry:stun`) + Ground Slam de área con partículas de debris basadas en el bloque inferior.
- **Cancelación de Caída:** Presionar Shift en el aire ejecuta Ground Slam y anula el daño por caída de forma nativa.
- **Skybreaker:** Shift + Clic Derecho mirando hacia arriba (>45°) lanza al jugador 15 bloques hacia arriba con inmunidad a caída y knockback.

---

### Sistema Katana

- **Sangrado:** Aplicado en cualquier golpe y sweep. Escala en daño y frecuencia según el nivel de stack acumulado.
- **BloodPact:** Vínculo con enemigos al dar Clic Derecho. Drena vida, aumenta velocidad y genera explosiones Blood Burst periódicas o remates Fatality devastadores.
- **Sweep:** Barrido mejorado que aplica daño completo y sangrado a objetivos secundarios.

---

### Sistema Scythe (Guadaña)

- **Scythe Slash:** Al atacar con cooldown completo (`>= 0.9F`), genera una entidad `EntityScytheSlash` que daña en un arco frontal de 4 bloques.
- **Esencia y Orbes:** Golpear aplica Lentitud; eliminar enemigos genera `EntityEssenceOrb` flotantes que cargan el medidor de Esencia del arma hasta `maxEssence`.
- **E-Dash / Ejecución:** Shift + Clic Derecho con Esencia al máximo embiste hacia adelante. Ejecuta instantáneamente a enemigos bajo el umbral de vida (`executeThreshold`) con daño absoluto, y aplica daño pesado + Sangrado a enemigos por encima del umbral.
- **Knockback Reducido:** Reduce el empuje del enemigo (`knockbackMultiplier`) para mantenerlo agrupado.

---

### Sistema Chain Blade (Cuchilla de Cadena)

- **Combate Dual:** Clic izquierdo lanza la cuchilla de la mano principal; Clic derecho lanza la de la mano secundaria de forma independiente.
- **Proyectil Físico (`EntityChainBlade`):** Vuela con auto-aim suave, cordón 3D con físicas catenarias (`RopePhysicsAPI`) y rango máximo gobernado por la propiedad `reach` de cada material.
- **Jump Hit:** Shift + Clic Derecho con dos cuchillas lanza ambos proyectiles simultáneamente. Al enganchar un enemigo:
  - El jugador salta 5 bloques al aire (`motionY ~ 0.9`).
  - El enemigo es arrastrado hacia el jugador con trayectoria hacia abajo (`-1.5 Y`) pasando por debajo de él.
  - Inflige daño x2 instantáneo (`damageMultiplier`).
  - Aplica Aturdimiento (`lethalweaponry:stun`) tras 20 ticks (1 segundo) de retención.
- **Stats Dinámicos Dual Wield:** `ChainBladeConfig.getBestDualWieldStats()` toma el valor más alto entre ambas manos para todas las bonificaciones (`jumpHeightBonus`, `lateralSpeedBonus`, `reach`, etc.).

---

## Red (Network)

Canal: `"lethalweaponry"` (SimpleNetworkWrapper)

| Paquete | Dirección | Propósito |
|---|---|---|
| `PacketSkybreaker` | C→S | Solicitar salto Skybreaker |
| `PacketForgeHammer` | C→S | Solicitar crafteo en Lethal Forge |
| `PacketRequestSyncConfig` | C→S | Solicitar config del servidor |
| `PacketSyncConfig` | S→C | Entregar config del servidor (WarHammer, Katana, Scythe, ChainBlade) |
| `PacketAOEParticleSpawn` | S→C | Spawn de partículas de Ground Slam |
| `PacketBleedingParticle` | S→C | Spawn de partículas de sangrado |
| `PacketBleedingSync` | S→C | Sync nivel de bleeding |
| `PacketBloodPactSync` | S→C | Sync estado completo del BloodPact |
| `PacketBloodPactVisual` | S→C | Partículas visuales del BloodPact |
| `PacketFatalityVisual` | S→C | Partículas de Fatality de la Katana |
| `PacketScytheSlash` | C→S | Notificar al servidor el barrido de la Scythe |
