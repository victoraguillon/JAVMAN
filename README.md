<div align="center">

<pre>
█████  ███  █   █ █   █  ███  █   █
    █ █   █ █   █ ██ ██ █   █ ██  █
    █ █   █ █   █ █ █ █ █   █ █ █ █
    █ █████ █   █ █   █ █████ █  ██
█   █ █   █ █   █ █   █ █   █ █   █
█████ █   █  █ █  █   █ █   █ █   █
      █   █   █   █   █ █   █ █   █
</pre>

### come puntos · evade fantasmas · sobrevive al laberinto

![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing-2B3BFF?style=for-the-badge)
![Estado](https://img.shields.io/badge/estado-completo-FFE13B?style=for-the-badge)
![Dependencias](https://img.shields.io/badge/dependencias-ninguna-54E1FF?style=for-the-badge)

</div>

---

## 🟡 ¿Qué es JAVMAN?

**JAVMAN** es un arcade de laberinto hecho en **Java + Swing**, inspirado en los clásicos de los años 80. Recorrés el laberinto comiendo todos los puntos mientras cuatro fantasmas con personalidades distintas intentan atraparte.

No es solo un Pac-Man con otro nombre: tiene su propio menú animado, sonido sintetizado por código, ranking binario y una capa de texto dibujada a resolución completa para que el HUD se vea nítido.

> **Objetivo:** comerte el laberinto, sobrevivir a los fantasmas y dejar tu nombre en el top 10.

---

## 🕹️ Ficha arcade

| Dato | Valor |
| --- | --- |
| Ventana | `672 × 864` píxeles |
| Lienzo lógico | `224 × 288` píxeles |
| Escalado | `×3` nearest-neighbor |
| Laberinto | `28 × 31` celdas |
| Fantasmas | 4, cada uno con su IA |
| Vidas | 3 + 1 vida extra a los 10.000 puntos |
| Ranking | Top 10 en archivo binario |
| Dependencias externas | Ninguna |

---

## 👻 El elenco

| Fantasma | Color | Personalidad |
| --- | :---: | --- |
| **Blinky** | 🔴 rojo | Persigue directo a JAVMAN. |
| **Pinky** | 💗 rosa | Apunta cuatro celdas delante de JAVMAN para cortarle el paso. |
| **Inky** | 🔵 cian | Usa la posición de Blinky para flanquear. |
| **Clyde** | 🟠 naranja | Se acerca… y cuando está cerca, huye a su esquina. |

Cuando comés una **píldora de poder**, todos se vuelven comestibles por unos segundos. El primer fantasma vale **200**, y la cadena sube a **400**, **800** y **1600**.

---

## 🎮 Controles

| Tecla | Acción |
| --- | --- |
| <kbd>↑</kbd> <kbd>↓</kbd> <kbd>←</kbd> <kbd>→</kbd> o <kbd>W</kbd><kbd>A</kbd><kbd>S</kbd><kbd>D</kbd> | Mover a JAVMAN |
| <kbd>P</kbd> | Pausar o reanudar |
| <kbd>M</kbd> | Silenciar o activar el sonido |
| <kbd>Esc</kbd> | Volver al menú |
| <kbd>Enter</kbd> | Confirmar en los menús |
| <kbd>↑</kbd> <kbd>↓</kbd> en el menú | Elegir opción |

---

## 🍒 Puntajes

| Acción | Puntos |
| --- | ---: |
| Punto chico | 10 |
| Píldora de poder | 50 |
| Fantasma comestible | 200 → 400 → 800 → 1600 |
| Fruta | según el nivel |
| Vida extra | al llegar a 10.000 |

### Frutas por nivel

| Nivel | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8+ |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Puntos | 100 | 300 | 500 | 700 | 1.000 | 2.000 | 3.000 | 5.000 |

La fruta aparece a los **70** y **170** puntos comidos, y desaparece si no la comés a tiempo.

---

## 🔊 El sonido también es código

JAVMAN no usa archivos de audio. Todos los efectos se generan en tiempo de ejecución con `javax.sound.sampled`:

- jingle de inicio,
- masticado alternado,
- píldora de poder,
- fantasma comido,
- fruta,
- muerte,
- subida de nivel,
- vida extra.

Si la máquina no tiene salida de audio, el juego sigue funcionando en silencio. Con <kbd>M</kbd> lo apagás y lo prendés cuando quieras.

---

## ✨ Lo que tiene adentro

- Laberinto clásico con túneles laterales y casa de fantasmas.
- Movimiento por grilla con buffer de giro: podés anticipar el próximo movimiento.
- IA propia para cada fantasma, con fases **scatter** y **chase**.
- Píldoras de poder con duración decreciente según el nivel.
- Frutas, vidas extra y dificultad progresiva.
- Menú animado con desfile de fantasmas y selección por teclado.
- Texto del HUD, `READY!` y `PAUSA` dibujado a resolución completa.
- Pausa, silencio y ranking integrados.
- Guardado atómico del ranking y respaldo automático si el archivo se corrompe.

---

## 🧱 Arquitectura

Separación por capas inspirada en MVC: el modelo no depende de Swing, la vista solo dibuja y el controlador coordina todo.

```text
src/javman/
├── app/
│   ├── Config.java              Constantes, velocidades y tabla de niveles
│   └── Main.java                Punto de entrada
├── modelo/
│   ├── Direccion.java           Direcciones y vectores
│   ├── EstadoJuego.java         Estados de la partida
│   ├── Fantasma.java            IA, estados y ojos
│   ├── JavMan.java              Movimiento, giro y boca
│   ├── Juego.java               Reglas, colisiones y eventos
│   ├── Mapa.java                Laberinto clásico
│   ├── Puntaje.java             Registro del ranking
│   └── Tablero.java             Celdas, puntos y caminos
├── controlador/
│   ├── BucleJuego.java          Lazo a ~60 FPS
│   ├── ControladorJuego.java    Coordinación general
│   └── EntradaTeclado.java      Teclas y atajos
├── vista/
│   ├── Paleta.java              Colores y fuente
│   ├── PanelInstrucciones.java  Pantalla de ayuda
│   ├── PanelJuego.java          Lienzo escalado + texto nítido
│   ├── PanelMenu.java           Menú animado
│   ├── PanelNombre.java         Ingreso del nombre
│   ├── PanelRanking.java        Top 10
│   ├── Renderizador.java        Dibujo del mundo y del HUD
│   ├── Sonido.java              Efectos sintetizados
│   └── VentanaPrincipal.java    Ventana y cambio de pantallas
└── persistencia/
    ├── FormatoPuntajes.java     Lectura y escritura binaria
    └── RepositorioPuntajes.java Carga, ordena, limita y respalda
```

---

## 🏆 Ranking binario

El top 10 se guarda en `datos/puntajes.dat`. El archivo se crea solo la primera vez que termina una partida.

<details>
<summary><strong>Ver formato del archivo</strong></summary>

<br>

```text
Cabecera   int   0x5041434D  ("PACM")
Versión    int   1
Cantidad   int   registros
Registro   UTF   nombre
           int   puntos
           int   nivel
           long  fecha en milisegundos
```

- Se guarda primero en un archivo temporal y luego se reemplaza de forma atómica.
- Si el archivo está corrupto, se renombra a `puntajes-AAAAMMDD-HHMMSS.bak` y se empieza de cero.
- Se conservan los 10 mejores, ordenados de mayor a menor.

</details>

---

## 🚀 Compilar y jugar

Solo necesitás **JDK 17 o superior**. Nada de Maven, Gradle ni dependencias externas.

### Windows (CMD)

```cmd
mkdir out
dir /s /b src\*.java > fuentes.txt
javac --release 17 -encoding UTF-8 -d out @fuentes.txt
java -cp out javman.app.Main
```

### Linux o macOS

```bash
mkdir -p out
find src -name "*.java" > fuentes.txt
javac --release 17 -encoding UTF-8 -d out @fuentes.txt
java -cp out javman.app.Main
```

---

## 🧑‍💻 Autores

<div align="center">

**Ruben Adarme** · **Victor M. Aguillón**

Proyecto de Programación Orientada a Objetos

</div>

---

<div align="center">

**`INSERT COIN`** · pulsá <kbd>ENTER</kbd> para empezar

<sub>Hecho con Java, Swing y cero frameworks.</sub>

</div>
