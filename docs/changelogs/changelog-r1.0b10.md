# LethalWeaponry r1.0b10
date: TBD

[ES]

## 🐛 Bug Fixes

- **UI / Banderas:** Corregido el problema de flags cortadas y baja calidad en el selector de idioma de todas las pantallas del mod. Las texturas ahora son RGBA puro (sin paleta indexada).
- **Changelog UI:** El indicador de nueva versión disponible se movió al footer, a la izquierda del botón "Guide". El tooltip ahora se renderiza correctamente usando el sistema nativo de X4UI.
- **Config / Sliders:** Corregida la edición directa de valores mediante el campo de texto del slider (precisión). El hit-test del campo de texto fallaba antes del primer frame renderizado; ahora las coordenadas se sincronizan en el momento del click.
- **Partículas AOE (WarHammer):** Aumentada la densidad de partículas por defecto de `x1.0` a `x2.0` para que el efecto sea claramente visible sin necesidad de configuración adicional.

[/ES]

[EN]

## 🐛 Bug Fixes

- **UI / Flags:** Fixed the flag switcher rendering cut and low-quality in all mod screens. Textures are now pure RGBA (no indexed palette).
- **Changelog UI:** The new release indicator has been moved to the footer, to the left of the "Guide" button. Tooltip now renders correctly using the native X4UI tooltip system.
- **Config / Sliders:** Fixed direct value editing via the slider's text field (precision input). The text field hit-test was failing before the first rendered frame; coordinates are now synced at click time.
- **AOE Particles (WarHammer):** Increased default particle density from `x1.0` to `x2.0` so the ground slam effect is clearly visible without any configuration needed.

[/EN]
