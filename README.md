# LethalWeaponry

[EN]
## IMPORTANT
(Outdated version, download from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lethalweaponry) for new versions, I hope Modrinth approves X4ui (required dependency))

LethalWeaponry is a mod for Minecraft Forge 1.12.2 that adds four types of specialized weapons:

- **WarHammer**: A heavy weapon focused on stunning targets, dealing area-of-effect (AoE) damage (Ground Slam), and offensive leaping (Skybreaker).
- **Katana**: A fast sword focused on stacking Bleeding effects and manipulating entities through the BloodPact system.
- **Scythe**: An execution and slicing scythe focused on gathering Essence, launching frontal slash waves (Scythe Slash), and performing instant-execution dashes (E-Dash).
- **Chain Blade**: Throwable chain-linked blades designed for simultaneous melee and ranged combat using true Dual Wielding.

## Main Features

- 20 new weapons:
  - Wooden, Stone, Iron, Golden, and Diamond WarHammer.
  - Wooden, Stone, Iron, Golden, and Diamond Katana.
  - Wooden, Stone, Iron, Golden, and Diamond Scythe.
  - Wooden, Stone, Iron, Golden, and Diamond Chain Blade.
- **WarHammer**:
  - Applies Stun to the primary target.
  - Deals AoE damage around the impact point (Ground Slam).
  - Native fall damage cancellation using the Sneak Slam.
  - Offensive leap ability (Skybreaker).
- **Katana**:
  - Stackable Bleeding applied on any successful attack.
  - Active BloodPact by Right-Clicking on an enemy.
  - "Madness" system that powers up the Fatality finisher.
  - "Fatality" attacks and periodic "Blood Burst" explosions.
  - Circular HUD clock and orbiting visual particles.
  - Native compatibility with SRP (Scape and Run Parasites) via configurable absolute damage.
- **Scythe**:
  - Frontal slash wave (`EntityHitSlash`) with AoE damage on every fully charged attack.
  - Absorbs Essence Orbs (`EntityEssenceOrb`) dropped by defeated enemies, and inflicts slowness on hit.
  - Active E-Dash skill with instant execution for weakened enemies (HP <= 35%).
  - Reduced knockback to keep victims clustered together.
- **Chain Blade**:
  - Throws projectiles attached to 3D physical chains (Tether).
  - True Dual Wielding: throw the offhand blade with right-click without interrupting the mainhand.
  - Custom cooldown indicators around the crosshair.
  - Dynamic 3D handle model when the weapon is flying in the air.
- Custom in-game configuration GUI (`items.json`, `server.json`, `client.json`).
- Flawless server-client synchronization for configs, HUD, and particles.
- Full JEI integration for the **Lethal Forge**.

## Documentation

- **In-Game Guide**: Access the in-game guide directly from the Main Menu ("LW Guide" Button).
- [Development Index](docs/INDEX.md)
- Changelogs: Check the `docs/changelogs/` folder.

## Project Status

LethalWeaponry is under active development. While we try to maintain backward compatibility with previous configurations, it is highly recommended to check the Changelog before each update.
[/EN]

[ES]
## IMPORTANTE
(Versión desactualizada, descárgala desde [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lethalweaponry) para versiones nuevas, espero que modrinth apruebe X4ui (dependencia requerida))

LethalWeaponry es un mod para Minecraft Forge 1.12.2 que agrega cuatro tipos de armas:

- **WarHammer**: Arma pesada enfocada en aturdimiento (stun), daño en área (Ground Slam) y saltos ofensivos (Skybreaker).
- **Katana**: Espada rápida enfocada en la acumulación de sangrado (Bleeding) y la manipulación de entidades mediante el sistema BloodPact.
- **Scythe**: Guadaña de corte y ejecución enfocada en la recolección de Esencia, ondas de corte frontales (Scythe Slash) y embestidas de ejecución instantánea (E-Dash).
- **Chain Blade**: Cuchillas con cadena arrojadizas diseñadas para combate cuerpo a cuerpo y a distancia simultáneo en Dual Wielding.

## Características principales

- 20 armas nuevas:
  - Wooden, Stone, Iron, Golden y Diamond WarHammer.
  - Wooden, Stone, Iron, Golden y Diamond Katana.
  - Wooden, Stone, Iron, Golden y Diamond Scythe.
  - Wooden, Stone, Iron, Golden y Diamond Chain Blade.
- **WarHammer**:
  - Stun al objetivo principal.
  - Daño AOE alrededor del impacto (Ground Slam).
  - Cancelación nativa de daño por caída con Sneak Slam.
  - Salto ofensivo (Skybreaker).
- **Katana**:
  - Bleeding acumulable en cualquier ataque exitoso.
  - BloodPact activo al dar Clic Derecho a un enemigo.
  - Sistema de "Madness" (Locura) que potencia el remate Fatality.
  - Ataques "Fatality" y explosiones periódicas "Blood Burst".
  - Reloj circular en el HUD y partículas orbitales.
  - Compatibilidad nativa con SRP (Scape and Run Parasites) vía daño absoluto configurable.
- **Scythe**:
  - Onda de corte frontal (`EntityHitSlash`) con daño de área en cada ataque cargado.
  - Absorción de orbes de esencia (`EntityEssenceOrb`) al derrotar enemigos y lentitud por impacto.
  - Habilidad activa E-Dash con ejecución instantánea para enemigos debilitados (HP <= 35%).
  - Knockback reducido para mantener a las víctimas agrupadas.
- **Chain Blade**:
  - Lanzamiento de proyectil enganchado a físicas de cadena (Tether) en 3D.
  - Auténtico Dual Wielding: lanza la mano secundaria con click derecho sin interrumpir la principal.
  - Indicadores de enfriamiento personalizados alrededor de la cruceta.
  - Modelo 3D de mango dinámico cuando el arma vuela en el aire.
- GUI propia de configuración (`items.json`, `server.json`, `client.json`).
- Sincronización servidor-cliente impecable para config, HUD y partículas.
- Completa integración con JEI para la **Lethal Forge**.

## Documentación

- **In-Game Guide**: Accede a la guía en el juego desde el Menú Principal (Botón "LW Guide").
- [Índice de Desarrollo](docs/INDEX.md)
- Changelogs: Revisa la carpeta `docs/changelogs/`.

## Estado del proyecto

LethalWeaponry está en desarrollo activo. Intenta conservar compatibilidad con configuraciones previas, pero se recomienda revisar el Changelog ante cada actualización.
[/ES]
