# JAVMAN

Arcade de laberinto desarrollado en Java con Swing, inspirado en los clásicos de los años 80.

**Autores:** Ruben Adarme y Victor M. Aguillón

## Descripción

JAVMAN es un juego arcade donde el jugador recorre un laberinto comiendo todos los puntos mientras escapa de cuatro fantasmas. Cada fantasma tiene una personalidad distinta de persecución. Al comer una píldora de poder, los fantasmas se vuelven vulnerables durante unos segundos.

Incluye varios niveles, sistema de vidas, frutas de bonificación, efectos de sonido sintetizados por código y una tabla de mejores puntajes guardada en un archivo binario.

## Controles

| Tecla | Acción |
| --- | --- |
| Flechas o WASD | Mover a JAVMAN |
| P | Pausar o reanudar |
| M | Silenciar o activar el sonido |
| Esc | Volver al menú |
| Enter | Confirmar en los menús |

## Estructura del proyecto

```
PROYECTO-2/
├── src/javman/
│   ├── app/          Arranque y configuración
│   ├── modelo/       Lógica del juego
│   ├── controlador/  Bucle, entrada y coordinación
│   ├── vista/        Interfaz gráfica y renderizado
│   └── persistencia/ Lectura y escritura de puntajes
├── datos/            Archivo binario de puntajes (se crea al jugar)
└── README.md
```

El proyecto sigue una separación por capas inspirada en MVC: el modelo no depende de Swing, la vista solo dibuja y el controlador coordina ambos.

## Compilación y ejecución

Requiere JDK 17 o superior.

En Windows (CMD):

```cmd
mkdir out
dir /s /b src\*.java > fuentes.txt
javac --release 17 -encoding UTF-8 -d out @fuentes.txt
java -cp out javman.app.Main
```

En Linux o macOS:

```bash
mkdir -p out
find src -name "*.java" > fuentes.txt
javac --release 17 -encoding UTF-8 -d out @fuentes.txt
java -cp out javman.app.Main
```

## Puntajes

La tabla de los 10 mejores puntajes se guarda en `datos/puntajes.dat` en formato binario. El archivo se crea automáticamente la primera vez que termina una partida.

## Estado

Implementación completa del juego: menú animado, laberinto, fantasmas, niveles, frutas, sonido y ranking binario.
