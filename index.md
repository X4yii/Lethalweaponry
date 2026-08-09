# LethalWeaponry

## Historial de Cambios

- **[Fecha Actual]**: Downgrade de la versión del proyecto de `r1.0b7` a `r1.0b6` en todos los archivos pertinentes (excepto los changelogs). Archivos modificados: `build.gradle`, `docs/es/USER_GUIDE.md`, `src/main/java/com/x4yi/lethalweaponry/LethalWeaponry.java`, `src/main/resources/mcmod.info`, `docs/en/USER_GUIDE.md`.
- **[Fecha Actual]**: Eliminación de scripts Python (.py) del repositorio local y remoto.
- **[Fecha Actual]**: Reemplazo de `Minecraft.getMinecraft()` por `FMLClientHandler.instance().getClient()` globalmente para solucionar el `NoSuchMethodError` reportado por el crash.
