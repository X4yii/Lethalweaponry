# LethalWeaponry (formerly Hammers Unbound)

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
  - Onda de corte frontal (`EntityScytheSlash`) con daño de área en cada ataque cargado.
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
