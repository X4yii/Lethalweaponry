# LethalWeaponry — Guía de Usuario

**Versión:** r1.0b9 | Minecraft Forge 1.12.2

LethalWeaponry añade cuatro tipos de armas especializadas, cada una con mecánicas de combate, habilidades activas y una estación de forja exclusiva.

---

## 1. Lethal Forge (Forja Letal)

Las armas del mod no se fabrican en una mesa de trabajo estándar. Deben forjarse en la **Lethal Forge**.

**Crafteo de la Forja:**
- Fila Superior: `[Vacío]` `[1 Bloque de Hierro]` `[Vacío]`
- Fila Central: `[1 Obsidiana]` `[1 Cubo de Lava]` `[1 Obsidiana]`
- Fila Inferior: `[1 Obsidiana]` `[1 Mesa de Crafteo]` `[1 Obsidiana]`

**Uso:**
La interfaz permite seleccionar el arma (WarHammer, Katana, Scythe, Chain Blade) y el material (Madera, Piedra, Hierro, Oro, Diamante). Requiere palos e hilos dependiendo del arma. Las recetas completas se pueden consultar mediante **Just Enough Items (JEI)**.

---

## 2. WarHammer (Martillo de Guerra)

Arma pesada enfocada en control de masas y daño de área.

### Aturdimiento y Ground Slam
Al atacar a un enemigo mientras caes (golpe crítico), se activan dos efectos simultáneos:
1. **Aturdimiento:** El objetivo principal queda inmovilizado y su IA se suspende.
2. **Ground Slam:** Genera una onda de choque radial que daña y aturde brevemente a todos los enemigos cercanos. El radio y la duración escalan con la altura de la caída.

### Cancelación de Caída
Caer al suelo sosteniendo el WarHammer mientras mantienes presionado **Shift** anula todo el daño de caída y genera un Ground Slam alrededor de ti.

### Skybreaker
Mantener **Shift** + Mirar hacia abajo + **Clic Derecho** te lanza al aire (requiere enfriamiento completo). El daño de caída resultante se cancela automáticamente. Aterrizar con **Shift** genera un Ground Slam masivo.

---

## 3. Katana

Arma rápida que aplica daño por sangrado acumulable e incluye control territorial.

### Sangrado (Bleeding)
Cualquier impacto con la Katana aplica cargas de sangrado al objetivo, infligiendo daño periódico que ignora la armadura. A mayor cantidad de cargas, el daño ocurre con mayor frecuencia.

### Scythe Slash (Onda de Corte)
Los ataques completamente cargados (cooldown al 100%) proyectan una onda horizontal física. Corta a múltiples enemigos frente a ti aplicando el daño completo del arma y las cargas de sangrado correspondientes.

### Blood Pact
Al presionar **Shift** + **Clic Derecho** sobre un enemigo, se establece un vínculo entre el jugador y los objetivos cercanos. El jugador obtendrá velocidad de movimiento y de ataque mientras el pacto esté activo.
- Recibir daño de un enemigo vinculado reduce drásticamente el tiempo restante del pacto.

### Fatality
Golpear a un enemigo vinculado consume el daño total almacenado durante el BloodPact en un único impacto masivo, curando al jugador y finalizando el vínculo de inmediato.

---

## 4. Scythe (Guadaña)

Arma de ejecución enfocada en el corte frontal en área y regeneración de recursos.

### Scythe Slash (Onda de Corte)
Al igual que la Katana, ataques completamente cargados lanzan un proyectil horizontal penetrante. Esta onda destruye inmediatamente vegetación, telarañas y bloques frágiles.

### Esencia y Lentitud
Cada golpe aplica lentitud al enemigo. Eliminar enemigos genera orbes de Esencia que el jugador absorbe para llenar el medidor del arma.

### E-Dash y Ejecución
Con el medidor de Esencia lleno, mantener **Shift** + **Clic Derecho** consume toda la esencia para impulsar al jugador hacia adelante, otorgándole inmunidad al daño temporalmente. Si impactas a entidades durante este desplazamiento, todo enemigo que esté por debajo del umbral de ejecución (por defecto 35% de salud) muere instantáneamente. Si están por encima del umbral, reciben daño multiplicado e ignoran resistencia.

---

## 5. Chain Blade (Cuchilla de Cadena)

Arma arrojadiza híbrida diseñada para usarse en pares (Dual Wielding).

### Combate Dual
- **Clic Izquierdo:** Ataque cuerpo a cuerpo y lanzamiento de la cuchilla principal.
- **Clic Derecho:** Lanzamiento de la cuchilla secundaria de forma independiente.
Si ambas están equipadas, el jugador se beneficia de atributos pasivos (mejora de salto, velocidad lateral y protección contra ataques terrestres en el aire) utilizando siempre los valores del mejor material equipado.

### Jump Hit
Mantener **Shift** + **Clic Derecho** con ambas cuchillas equipadas lanza las dos al mismo tiempo. Al enganchar un enemigo, el jugador es impulsado hacia arriba mientras el objetivo es arrastrado ferozmente hacia el suelo, infligiendo daño doble y aturdiéndolo por 1 segundo.

---

## 6. Encantamientos

Exclusivos para las armas de LethalWeaponry:

*   **Devolution (Nivel I-III):** Exclusivo para Katana, WarHammer y Scythe. Reduce los puntos de adaptación de los parásitos SRP y tiene probabilidad de restar puntos pasivamente.
*   **Hemophilia (Nivel I):** Exclusivo para Katana. El sangrado causa daño adicional equivalente a un porcentaje de la salud máxima del enemigo (capado en jefes).
*   **Soul Harvest (Nivel I-III):** Exclusivo para Scythe. Probabilidad de generar orbes curativos al golpear enemigos con el ataque básico.
*   **Severance (Nivel I):** Exclusivo para WarHammer. Los ataques críticos reducen significativamente la armadura del objetivo temporalmente.

---

## 7. Interfaces (HUD & Configuración)

### HUD Editor
El mod cuenta con indicadores en pantalla para los cooldowns de habilidades, pactos de sangre e indicadores de doble empuñadura.
Para reposicionar la interfaz, entra al mundo, presiona la tecla configurada o usa el menú Mod Options y accede al **HUD Editor**. Aquí puedes arrastrar, soltar y ajustar cada panel visual. Mantener **Shift** muestra todos los elementos ocultos temporalmente para facilitar su reubicación.

### Menú de Configuración
Todo el comportamiento lógico del servidor y las preferencias del cliente son accesibles in-game a través de una interfaz rediseñada. Incluye categorías colapsables y barra de búsqueda en tiempo real.
