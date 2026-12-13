# eShokMusic

Reproductor de música local para Android. Experiencia premium, minimalista, geométrica y sin publicidad.

## Identidad

- Tema oscuro: negro profundo y superficies grafito.
- Violeta principal: `#6C4AB6`.
- Violeta claro: `#CBB9E8`.
- Geometría distintiva, espacios limpios y controles directos.

## Plataforma

- Android 10 o superior (API 29).
- Kotlin + Jetpack Compose.
- Java 17.
- AndroidX Media3 / ExoPlayer.
- MediaSession para integración con controles multimedia del sistema.

## Roadmap

- **Fase 0:** arquitectura y base Android.
- **Fase 1:** motor de reproducción, servicio multimedia y controles.
- **Fase 2:** biblioteca local, MediaStore y navegación.
- **Fase 3:** cola, listas, búsqueda y persistencia.
- **Fase 4:** ecualizador y visualizador.
- **Fase 5:** letras LRC y crossfade.
- **Fase 6:** pruebas en dispositivos, optimización y publicación.

## Estado de la versión 0.1.0.002

### Fase 0
- Estructura Android con Kotlin y Jetpack Compose.
- Tema oscuro premium y marca geométrica inicial.
- Configuración Gradle, Java 17 y Android API 29+.

### Fase 1
- Motor AndroidX Media3 / ExoPlayer.
- `MediaSessionService` para reproducción fuera de la pantalla principal.
- Integración de sesión multimedia con notificación y controles del sistema.
- Gestión automática de audio focus.
- Pausa al desconectar auriculares o cambiar la salida de audio.
- Wake mode local para mantener la reproducción durante la pantalla apagada.
- Selector del sistema para abrir archivos `audio/*`.
- Permiso persistente de lectura del archivo seleccionado.
- Reproducir, pausar, buscar posición y saltar 10 segundos.
- Indicador de progreso y duración.

## Alcance que sigue pendiente

La selección individual de archivos ya permite probar el motor. La biblioteca automática con MediaStore, navegación real por canciones/álbumes/carpetas, cola de reproducción y recuperación de la última sesión corresponden a las fases 2 y 3.

## Principios

1. Reproducción local como función central y sin conexión.
2. Sin publicidad ni telemetría innecesaria.
3. Arquitectura modular y pruebas para la lógica importante.
4. Fluidez, accesibilidad y consumo razonable de batería.
