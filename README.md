# eShokMusic

Reproductor de música local para Android, diseñado para ofrecer una experiencia rápida, elegante y sin publicidad.

## Objetivo

Crear un reproductor de audio centrado en la biblioteca local del usuario. La experiencia principal debe funcionar sin conexión a Internet y sin depender de servicios de streaming.

## Plataforma y tecnología

- Android 10 o superior (API 29).
- Kotlin.
- Jetpack Compose.
- AndroidX Media3 / ExoPlayer.
- MediaSession para controles del sistema, notificaciones y dispositivos externos.
- MediaStore y Storage Access Framework para descubrir y seleccionar música local.
- Room para datos persistentes de biblioteca y listas; DataStore para preferencias.

## Identidad visual

- Tema oscuro como base.
- Negro profundo con acentos violeta.
- Color violeta principal: `#6C4AB6`.
- Violeta claro: `#CBB9E8`.
- Interfaz minimalista, fluida y consistente.

## Funciones previstas

### Núcleo
- Escaneo de música local y actualización de biblioteca.
- Reproducción, pausa, anterior, siguiente y búsqueda dentro de la pista.
- Cola de reproducción y reproducción aleatoria/repetición.
- Controles desde notificación, pantalla bloqueada y auriculares.
- Persistencia de la última canción y posición de reproducción.

### Biblioteca
- Canciones, álbumes, artistas y carpetas.
- Búsqueda local.
- Listas de reproducción.
- Portadas y metadatos disponibles en archivos locales.

### Experiencia de audio
- Ecualizador.
- Visualizador de audio.
- Letras locales (LRC).
- Crossfade configurable.

## Principios del proyecto

1. Primero reproducción estable y biblioteca local.
2. No introducir funciones en línea en la primera versión.
3. No incluir publicidad ni telemetría innecesaria.
4. Mantener una arquitectura modular y pruebas para la lógica importante.
5. Priorizar fluidez, accesibilidad y consumo razonable de batería.

## Roadmap

- **Fase 0:** arquitectura, estructura Android y configuración de compilación.
- **Fase 1:** motor de reproducción, servicio en primer plano y MediaSession.
- **Fase 2:** biblioteca local, permisos y navegación.
- **Fase 3:** cola, listas, búsqueda y persistencia.
- **Fase 4:** ecualizador y visualizador.
- **Fase 5:** letras LRC y crossfade.
- **Fase 6:** pruebas en dispositivos, optimización y publicación.

## Estado

Proyecto iniciado. El repositorio comienza con la especificación funcional y técnica; la implementación se incorporará por fases verificables.
