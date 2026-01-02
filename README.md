# VoxPopuli - Sistema de Votaciones para Minecraft

Plugin para Minecraft Java 1.21.11 que implementa un sistema de votaciones globales periódicas mediante diálogos obligatorios.

## Descripción

VoxPopuli crea votaciones automáticas donde todos los jugadores conectados deben elegir entre dos opciones presentadas en un diálogo modal. Las opciones contienen dilemas con ventajas y desventajas, y la opción ganadora se aplica globalmente a todos los jugadores.

## Características

- Sistema de votaciones automáticas y periódicas
- Diálogos obligatorios que no se pueden cerrar sin votar
- Cuenta regresiva antes de cada votación (30 segundos de aviso + 10 segundos de cuenta atrás)
- Tiempo límite de votación (30 segundos por defecto)
- Sistema de preguntas aleatorias sin repetición
- Resultados detallados mostrando quién votó por cada opción
- Aplicación automática de efectos según la opción ganadora

## Comandos

### Comando principal
```
/vox-populi [subcomando]
```

Aliases: `/vp`, `/voxpopuli`

### Subcomandos

- **start**: Inicia el sistema automático de votaciones
  ```
  /vox-populi start
  ```

- **stop**: Detiene el sistema automático de votaciones
  ```
  /vox-populi stop
  ```

- **show**: Lanza una votación inmediata de prueba (sin esperar el temporizador)
  ```
  /vox-populi show
  ```

- **reload**: Recarga la configuración desde config.yml sin reiniciar el servidor
  ```
  /vox-populi reload
  ```

- **config time \<minutos\>**: Establece el tiempo entre votaciones
  ```
  /vox-populi config time 10
  ```

## Permisos

- `voxpopuli.admin` - Permite usar todos los comandos del plugin (por defecto: operadores)

## Configuración

Archivo: `plugins/VoxPopuli/config.yml`

```yaml
# Tiempo entre votaciones en minutos
time: 5

# Tiempo de votacion en segundos
voting-time: 30

# Tiempo de aviso antes de la votacion en segundos
warning-time: 30
```

## Funcionamiento del Sistema

### Ciclo de Votación

1. **Inicio del temporizador**: Al ejecutar `/vox-populi start`
2. **Aviso previo**: 30 segundos antes de la votación, mensaje en chat
3. **Cuenta regresiva**: Últimos 10 segundos (10, 9, 8, 7, 6, 5, 4, 3, 2, 1)
4. **Apertura del diálogo**: Se muestra automáticamente a todos los jugadores
5. **Votación**: Los jugadores tienen 30 segundos para votar
6. **Cierre anticipado**: Si todos votan antes del tiempo, se cierra automáticamente
7. **Resultados**: Se muestran en el chat con:
   - Lista de votantes de cada opción
   - Opción ganadora
   - Efectos que se aplicarán
8. **Aplicación de efectos**: La opción ganadora se aplica globalmente
9. **Reinicio del ciclo**: El temporizador vuelve a comenzar

### Sistema de Diálogos

- **Título**: "¿Qué prefieres?"
- **Opciones**: Dos botones (rojo a la izquierda, azul a la derecha)
- **Contenido**: Cada opción muestra título, descripción, ventaja (+) y desventaja (-)
- **No cancelable**: El diálogo no puede cerrarse con ESC sin votar
- **Juego activo**: El servidor continúa funcionando normalmente durante la votación

### Sistema de Preguntas

Las preguntas se seleccionan aleatoriamente de una lista predefinida. Características:

- Cada pregunta es un dilema con ventaja y desventaja
- Las opciones usadas no se repiten hasta agotar todas
- Cuando se agotan todas las opciones, se reinicia la lista
- Actualmente incluye 8 opciones diferentes (expandible)

#### Opciones Implementadas

1. **Velocidad Aumentada**: Velocidad II vs Hambre aumentada
2. **Poder Bruto**: Fuerza II vs Reducción de vida máxima
3. **Armadura Natural**: Resistencia II vs Lentitud I
4. **Curación Acelerada**: Regeneración II vs Ceguera periódica
5. **Lluvia de Recursos**: Items aleatorios vs Pérdida de XP
6. **Salto Mejorado**: Salto II vs Daño de caída duplicado
7. **Ojos de Gato**: Visión nocturna vs Debilidad I
8. **Sigilo Total**: Invisibilidad vs Partículas de humo

## Estructura del Proyecto

```
src/main/java/com/meliory/voxpopuli/
├── VoxPopuli.java                      # Clase principal del plugin
├── commands/
│   └── VoxPopuliCommand.java           # Gestor de comandos
├── listeners/
│   └── DialogListener.java             # Listener para respuestas de diálogos
├── managers/
│   ├── QuestionManager.java            # Gestor de preguntas aleatorias
│   ├── TimerManager.java               # Gestor del temporizador (VoxPopuliReloj)
│   └── VotingManager.java              # Gestor de votaciones y diálogos
└── models/
    └── VotingOption.java               # Modelo de opción de votación

src/main/resources/
├── config.yml                          # Configuración por defecto
└── plugin.yml                          # Metadatos del plugin
```

## Compilación

### Requisitos
- Java 21 o superior
- Gradle 8.8 o superior

### Compilar el plugin
```bash
./gradlew build
```

El archivo JAR se generará en: `build/libs/vox-populi-plugin-1.0.0.jar`

### Ejecutar servidor de prueba
```bash
./gradlew runServer
```

## Instalación

1. Descarga Paper 1.21.11 desde [papermc.io](https://papermc.io/downloads/paper)
2. Coloca el JAR del plugin en la carpeta `plugins/`
3. Inicia el servidor
4. Configura el plugin editando `plugins/VoxPopuli/config.yml`
5. Ejecuta `/vox-populi start` para iniciar el sistema

## Compatibilidad

- **Minecraft**: 1.21.11
- **Servidor**: Paper/Spigot 1.21.11
- **Java**: 21+
- **Sistema de diálogos**: Requiere Minecraft 1.21.6+ (sistema de diálogos introducido en esta versión)

## Notas Técnicas

### Sistema de Diálogos

El plugin utiliza el sistema de diálogos nativo de Minecraft introducido en la versión 1.21.6. Los diálogos se muestran mediante el comando `/dialog show` con formato SNBT (String NBT).

### Manejo de Votos

Los votos se registran mediante comandos ejecutados desde los botones del diálogo:
- Botón rojo: `/voxpopuli:vote red`
- Botón azul: `/voxpopuli:vote blue`

Estos comandos son interceptados por `DialogListener` y procesados internamente.

### Jugadores que Entran/Salen

- Si un jugador entra durante una votación, se le muestra el diálogo automáticamente
- Si un jugador sale sin votar, se cuenta como "sin voto"
- Los efectos se aplican solo a jugadores online al momento de finalizar

## Ampliaciones Futuras

El sistema está diseñado para ser fácilmente ampliable:

- Agregar más opciones en `QuestionManager.initializeOptions()`
- Implementar efectos específicos en `VotingOption.applyEffects()`
- Personalizar tiempos en `config.yml`
- Agregar categorías de preguntas
- Sistema de estadísticas de votaciones
- Integración con sistemas de economía

## Autor

Desarrollado por Meliory (Albert Sanchez)

## Licencia

All Rights Reserved

## Enlaces de Referencia

Estos son los enlaces utilizados durante el desarrollo:

- [Minecraft Dialog Wiki](https://minecraft.wiki/w/Dialog)
- [Minecraft /dialog Command](https://minecraft.wiki/w/Commands/dialog)
- [Dialog Generator - Misode](https://misode.github.io/dialog/)
- [PaperMC Dialog API Documentation](https://docs.papermc.io/paper/dev/dialogs/)
- [PaperMC Downloads](https://papermc.io/downloads/)
- [Paper API Javadocs](https://jd.papermc.io/paper/1.21.11/)
