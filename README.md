# eShokMusic

Reproductor de música local para Android. Experiencia premium, minimalista, geométrica y sin publicidad.

## Identidad
- Tema oscuro, negro profundo y superficies grafito.
- Violeta principal: `#6C4AB6`.
- Violeta claro: `#CBB9E8`.
- Diseños geométricos distintivos, espacios limpios y controles directos.

## Plataforma
- Android 10 o superior (API 29).
- Kotlin + Jetpack Compose.
- Java 17.
- AndroidX Media3 / ExoPlayer.
- MediaSession para controles multimedia del sistema.
- MediaStore para indexar la biblioteca local.

## Versiones y roadmap
- **0.1.0.001:** arquitectura Android y primera base visual.
- **0.1.0.002:** motor Media3, MediaSession y controles de reproducción.
- **0.1.0.003:** biblioteca local con MediaStore, canciones, álbumes, carpetas y búsqueda.
- **0.1.0.004:** configuración con actualizaciones directas desde GitHub Releases e instalación guiada del APK.
- **Fase 3:** cola avanzada, listas de reproducción y persistencia de sesión.
- **Fase 4:** ecualizador y visualizador.
- **Fase 5:** letras LRC y crossfade.
- **Fase 6:** pruebas en dispositivos, optimización y publicación.

## Estado de 0.1.0.004

- Consulta la versión más reciente desde GitHub Releases.
- Descarga el APK oficial publicado por el workflow de GitHub Actions.
- Abre el instalador del sistema Android; la instalación siempre requiere confirmación del usuario.
- GitHub Actions compila el APK y lo adjunta automáticamente a la publicación de cada rama `release/**`.

## Estado de 0.1.0.003

### Biblioteca local
- Solicitud de permiso de audio adecuada a Android 10-12 y Android 13+.
- Escaneo de música local con MediaStore en hilo de fondo.
- Listado de canciones con título, artista, álbum y duración.
- Vistas agrupadas por álbum y carpeta.
- Búsqueda por canción, artista y álbum.
- Acción manual para volver a escanear.
- Reproducción de una canción y creación de cola con los resultados filtrados.
- Mini reproductor persistente en la pantalla de biblioteca, con anterior, siguiente, play/pause y progreso.
- Identidad geométrica violeta para portadas sin arte disponible.

### Reproducción
- Motor AndroidX Media3 / ExoPlayer.
- Servicio MediaSession en segundo plano.
- Controles del sistema, gestión de audio focus y pausa al desconectar auriculares.
- Selector manual de archivos incorporado en la versión anterior.

## Principios
1. Reproducción local como función central y sin conexión.
2. Sin publicidad ni telemetría innecesaria.
3. Arquitectura modular y pruebas para la lógica importante.
4. Fluidez, accesibilidad y consumo razonable de batería.


## 0.1.0.006

- Rediseño adaptable del reproductor a pantalla completa para evitar recortes y desbordamientos en distintas resoluciones.
- Nueva línea de tiempo táctil con estrella polar luminosa y animación de destello sutil.
- Mini reproductor actualizado con el mismo indicador polar.
- Ajustes de márgenes seguros, jerarquía visual, tamaños y distribución de pestañas en la biblioteca.
- Se conserva el motor Media3, la MediaSession y todos los controles de reproducción.


## 0.1.0.007

- Se corrige la aparición tardía del mini reproductor: ahora se muestra al seleccionar una canción, sin salir y volver a entrar.
- Nueva portada editorial en la biblioteca, navegación por pestañas minimalistas y tarjetas de canciones renovadas.
- Mini reproductor flotante con controles circulares y línea de tiempo de estrella polar.
- Se conserva el motor de reproducción, notificación multimedia y firma permanente.


## 0.1.0.008

- Reproductor completo renovado con carátula real del álbum cuando está disponible y fallback gráfico cuando no existe.
- Carátula con animación de pulso suave durante la reproducción.
- Cierre del reproductor completo mediante gesto de deslizar hacia abajo desde la pestaña superior.
- Línea de tiempo ondulada con estrella polar flotante y efecto de brillo animado.
- Controles rediseñados con superficies circulares y jerarquía visual nueva.
- El mini reproductor reutiliza la carátula del tema actual.


## 0.1.0.009

- Se elimina el bloque alto de bienvenida para liberar espacio a la biblioteca.
- Nuevo banner compacto de aurora boreal animada en la pantalla principal.
- La estrella polar queda anclada exactamente sobre la curva ondulada de progreso.
- Encabezado del reproductor simétrico y centrado, sin el destello superior derecho.
- Controles anterior, siguiente y saltos de 10 segundos rediseñados para combinar con el botón principal.
