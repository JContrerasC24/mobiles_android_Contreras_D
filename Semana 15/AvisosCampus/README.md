# AvisosCampus â€” Semana 15

Aplicación de notificaciones locales con Kotlin, Jetpack Compose y Material 3. Permite emitir avisos, programar un recordatorio de 10 segundos, escuchar el modo avión y consultar los últimos 20 avisos. Todos los datos son ficticios; no necesita Internet ni claves.

## Procedencia y ramas

Proyecto construido desde cero siguiendo los contratos de GLAB-S15-JLEONS-2026, porque no se recibió un proyecto base del docente. El estudiante comunicó autorización para utilizar IA en ambas fases. La asistencia utilizada fue Codex; no se atribuye trabajo a Gemini ni se presenta esta base como trabajo sin asistencia.

- `main`: implementación funcional por pasos, con los diez mensajes de commit de la guía.
- `mejora-ia`: mejoras funcionales y visuales, conservando la fase base y el historial previo del repositorio.

## Ejecutar

Abrir **esta carpeta** en Android Studio, no la raíz de todas las semanas. Usar JDK 21 (JBR de Android Studio), el SDK configurado en Gradle y un emulador API 33 o superior para probar el permiso. Android Studio genera `local.properties` con `sdk.dir`; no se versiona. Compilación comprobada con compileSdk 37, targetSdk 37, minSdk 24 y Gradle 9.5.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

## Estructura

```text
app/src/main/
â”œâ”€â”€ AndroidManifest.xml
â”œâ”€â”€ java/com/tecsup/avisoscampus/
â”‚   â”œâ”€â”€ MainActivity.kt
â”‚   â”œâ”€â”€ AvisosApp.kt
â”‚   â”œâ”€â”€ model/Modelos.kt
â”‚   â”œâ”€â”€ data/AvisosRepository.kt
â”‚   â”œâ”€â”€ notificacion/Notificador.kt
â”‚   â”œâ”€â”€ receiver/ModoAvionReceiver.kt
â”‚   â”œâ”€â”€ viewmodel/AvisosViewModel.kt
â”‚   â”œâ”€â”€ viewmodel/AvisosViewModelFactory.kt
â”‚   â””â”€â”€ ui/
â”‚       â”œâ”€â”€ PantallaAvisos.kt
â”‚       â”œâ”€â”€ HistorialAvisos.kt
â”‚       â””â”€â”€ theme/Theme.kt
â””â”€â”€ res/drawable/ic_notificacion.xml
app/src/test/java/com/tecsup/avisoscampus/AvisosViewModelTest.kt
```

## MVVM + Repository

```mermaid
flowchart LR
    U[Pantalla: botones y switch] --> V[AvisosViewModel]
    V --> R[AvisosRepository interface]
    R --> M[AvisosRepositoryMemoria]
    M -->|StateFlow historial| U
    V -->|SharedFlow evento| U
    U --> N[Notificador]
    N --> A[Android NotificationManager]
    B[ModoAvionReceiver] -->|callback Boolean| V
```

El ViewModel no recibe Context, no importa NotificationManager ni registra receptores. La pantalla posee el contexto, recoge los eventos y llama al Notificador. Cada receptor registrado se retira en `onDispose`. `HistorialAvisos` recibe datos, no el ViewModel.

## Funcionalidades y commits base

| Paso | Commit | Función |
|---|---|---|
| 0 | 6b2d95c | Proyecto base compilable |
| 1 | e906b20 | Canal Avisos en Application |
| 2 | 8722616 | Permiso y estados |
| 3 | 06bc372 | Notificación inmediata con ID del aviso |
| 4 | 40440df | PendingIntent inmutable y autocancelación |
| 5 | f2da99d | Cuenta regresiva, Job y cancelación |
| 6 | 7f5f9f2 | Receptor de modo avión con switch |
| 7 | 64b109c | Historial con los 20 más recientes |
| 8 | 29fe42d | Permiso denegado, mensaje y ajustes |
| 9 | Commit de este documento | README y capturas |

## Pruebas realizadas

Validación el 27/11/2026 en Pixel 6 emulado, API 37. Las capturas son del emulador real; el reloj del dispositivo puede diferir de la zona horaria del estudiante.

- [x] Compilación de cada etapa.
- [x] Canal `avisos` registrado con importancia DEFAULT (3).
- [x] Diálogo del sistema para POST_NOTIFICATIONS; estado Denegado al rechazar.
- [x] Abrir ajustes llega a las notificaciones de AvisosCampus.
- [x] Conceder en ajustes y volver a pulsar Permitir cambia a Permitido y borra el mensaje.
- [x] Dos pulsaciones generan dos avisos independientes (verificados IDs 2 y 3).
- [x] Tocar una notificación abre MainActivity y retira el aviso tocado.
- [x] Recordatorio muestra Faltan 10 s y notifica al finalizar.
- [x] Recordatorio llega con la app minimizada.
- [x] Cancelación: no registra ni emite el recordatorio; validación unitaria adicional con tiempo virtual.
- [x] Modo avión activado/desactivado con escucha habilitada genera ambos avisos.
- [x] Escucha deshabilitada: los cambios de modo avión no agregan entradas.
- [x] Rotación durante el temporizador: conserva el historial y finaliza el recordatorio.
- [x] Permiso denegado: no cierra la aplicación; conserva el aviso y muestra explicación.
- [x] Cinco pruebas unitarias: control de escucha, recuperación del permiso, temporizador sin duplicados, cancelar/reiniciar e IDs/orden.

## Capturas de la fase base

### 1. Notificaciones distintas en el panel
![Notificaciones](docs/capturas/01-notificaciones.png)
### 2. Recordatorio con cuenta regresiva
![Recordatorio](docs/capturas/02-recordatorio.png)
### 3. Receptor del modo avión activo
![Modo avión](docs/capturas/03-modo-avion.png)
### 4. Historial ordenado
![Historial](docs/capturas/04-historial.png)
### 5. Permiso denegado sin cierre
![Permiso denegado](docs/capturas/05-permiso-denegado.png)

## Para pensar

1. **¿Por qué canal y permiso?** El canal clasifica notificaciones y permite que el usuario configure su importancia desde Android 8. POST_NOTIFICATIONS autoriza su publicación desde Android 13. Sin canal válido no se publica en versiones que lo requieren; sin permiso se registra el aviso en el historial pero no se muestra. Antes de API 33 no existe ese diálogo de permiso, aunque el usuario puede bloquear notificaciones en ajustes.
2. **¿Por qué emitir un evento?** El ViewModel decide y registra el aviso sin depender del sistema Android. La pantalla recibe el evento y el Notificador realiza la operación que necesita Context. StateFlow representa el estado actual; SharedFlow transporta el evento de mostrar.
3. **¿Qué ocurre con el mismo ID?** Para la misma aplicación y etiqueta, publicar otra notificación con el mismo ID actualiza la existente. Por eso se usa el ID distinto del aviso.
4. **¿Por qué onReceive corto y retirar el receptor?** Se ejecuta en el hilo principal y debe retornar pronto. Solo valida la acción y llama al callback. Retirarlo evita registros sobrantes y referencias a pantallas que ya no existen.
5. **¿Local o push?** Local para avisos generados por la app o eventos del dispositivo, sin servidor. Push de Firebase cuando el origen es un servidor remoto: por ejemplo, una comunicación del campus enviada a varios estudiantes. Esta fase no integra Firebase.

## Límites conocidos

El historial está en memoria: resiste rotación mientras se conserva el ViewModel, pero no la muerte del proceso. El temporizador es una corrutina, no una alarma persistente: minimizar no equivale a forzar detención. Si Android destruye el proceso, no se promete entregar el recordatorio. Las notificaciones también pueden estar bloqueadas a nivel de aplicación o de canal; Notificador devuelve false en esos casos. La fase 2 puede ampliar estas capacidades sin modificar la separación MVVM.

## Fase 2 — mejora-ia

La rama conserva la base completa de main y el trabajo anterior de Semana 12. Se integró con merge, sin reescribir la historia.

| Commit | Mejora | Archivos principales |
|---|---|---|
| `25c904f` | Canal Urgentes para recordatorios | Notificador.kt, Modelos.kt, AvisosViewModel.kt, pruebas |
| `2401858` | Mensaje expandido con BigTextStyle | Notificador.kt, AvisosViewModel.kt |
| `c17f3f7` | Conexión y desconexión del cargador, con escucha independiente | CargadorReceiver.kt, AvisosViewModel.kt, PantallaAvisos.kt, Modelos.kt, pruebas |
| `618d820` | Tema oscuro, tarjetas numeradas, botones amplios, cuenta regresiva visual y cambios de tamaño animados | Theme.kt, PantallaAvisos.kt, HistorialAvisos.kt, MainActivity.kt |

Los tres primeros cambios son funcionales; el rediseño es adicional. Los receptores permanecen fuera del ViewModel y se retiran en onDispose. No requiere Internet, Firebase ni clave API.

### Comprobación final de la mejora (27/11/2026)

- `assembleDebug`: correcto, APK generado.
- `testDebugUnitTest`: siete pruebas, cero fallos. Incluyen prioridad exclusiva del recordatorio y escucha independiente del cargador.
- `lintDebug`: cero errores. Permanecen recomendaciones de actualización de dependencias y de catálogo de versiones.
- Emulador API 37: BigTextStyle muestra todo el texto; tocar la notificación conserva la sesión y el historial (singleTop).
- Emulador API 37: conexión y desconexión del cargador registradas y notificadas.
- Emulador API 37: recordatorio recibido con app minimizada, canal `urgentes`, importancia 4 (HIGH), confirmado con dumpsys notification.
- Captura de interfaz revisada: controles legibles, contraste de barras del sistema corregido.
- Las pruebas manuales no sustituyen una comprobación en teléfono físico; no se afirma ejecución en otras versiones Android.

Comando de verificación desde la carpeta del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --no-configuration-cache
```

### Capturas reales de la mejora

![Interfaz mejorada](docs/capturas/mejora-01-interfaz.png)
![Texto ampliado](docs/capturas/mejora-02-texto-ampliado.png)
![Receptor del cargador](docs/capturas/mejora-03-cargador.png)

### Evidencia para la evaluación

1. Abrir el historial de `main` filtrado por `Semana 15/AvisosCampus`: muestra las diez etapas de la guía más la corrección de navegación.
2. Abrir el historial de `mejora-ia` filtrado por la misma carpeta: muestra las tres mejoras funcionales, el rediseño y esta documentación.
3. Revisar `PROMPTS.md` para la asistencia utilizada y las decisiones adoptadas.
4. Para ejecutar una versión, abrir `Semana 15/AvisosCampus` en Android Studio desde la rama correspondiente. No mezclar las dos ramas antes de la evaluación.

El historial de GitHub demuestra los commits publicados; el código y las capturas complementan esa evidencia. Cada commit de implementación se publicó individualmente.
