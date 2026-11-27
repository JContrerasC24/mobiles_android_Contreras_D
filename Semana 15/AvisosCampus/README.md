# AvisosCampus â€” Semana 15

AplicaciÃ³n de notificaciones locales con Kotlin, Jetpack Compose y Material 3. Permite emitir avisos, programar un recordatorio de 10 segundos, escuchar el modo aviÃ³n y consultar los Ãºltimos 20 avisos. Todos los datos son ficticios; no necesita Internet ni claves.

## Procedencia y ramas

Proyecto construido desde cero siguiendo los contratos de GLAB-S15-JLEONS-2026, porque no se recibiÃ³ un proyecto base del docente. El estudiante comunicÃ³ autorizaciÃ³n para utilizar IA en ambas fases. La asistencia utilizada fue Codex; no se atribuye trabajo a Gemini ni se presenta esta base como trabajo sin asistencia.

- `main`: implementaciÃ³n funcional por pasos, con los diez mensajes de commit de la guÃ­a.
- `mejora-ia`: mejoras funcionales y visuales, conservando la fase base y el historial previo del repositorio.

## Ejecutar

Abrir **esta carpeta** en Android Studio, no la raÃ­z de todas las semanas. Usar JDK 21 (JBR de Android Studio), el SDK configurado en Gradle y un emulador API 33 o superior para probar el permiso. Android Studio genera `local.properties` con `sdk.dir`; no se versiona. CompilaciÃ³n comprobada con compileSdk 37, targetSdk 37, minSdk 24 y Gradle 9.5.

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

| Paso | Commit | FunciÃ³n |
|---|---|---|
| 0 | 6b2d95c | Proyecto base compilable |
| 1 | e906b20 | Canal Avisos en Application |
| 2 | 8722616 | Permiso y estados |
| 3 | 06bc372 | NotificaciÃ³n inmediata con ID del aviso |
| 4 | 40440df | PendingIntent inmutable y autocancelaciÃ³n |
| 5 | f2da99d | Cuenta regresiva, Job y cancelaciÃ³n |
| 6 | 7f5f9f2 | Receptor de modo aviÃ³n con switch |
| 7 | 64b109c | Historial con los 20 mÃ¡s recientes |
| 8 | 29fe42d | Permiso denegado, mensaje y ajustes |
| 9 | Commit de este documento | README y capturas |

## Pruebas realizadas

ValidaciÃ³n el 27/11/2026 en Pixel 6 emulado, API 37. Las capturas son del emulador real; el reloj del dispositivo puede diferir de la zona horaria del estudiante.

- [x] CompilaciÃ³n de cada etapa.
- [x] Canal `avisos` registrado con importancia DEFAULT (3).
- [x] DiÃ¡logo del sistema para POST_NOTIFICATIONS; estado Denegado al rechazar.
- [x] Abrir ajustes llega a las notificaciones de AvisosCampus.
- [x] Conceder en ajustes y volver a pulsar Permitir cambia a Permitido y borra el mensaje.
- [x] Dos pulsaciones generan dos avisos independientes (verificados IDs 2 y 3).
- [x] Tocar una notificaciÃ³n abre MainActivity y retira el aviso tocado.
- [x] Recordatorio muestra Faltan 10 s y notifica al finalizar.
- [x] Recordatorio llega con la app minimizada.
- [x] CancelaciÃ³n: no registra ni emite el recordatorio; validaciÃ³n unitaria adicional con tiempo virtual.
- [x] Modo aviÃ³n activado/desactivado con escucha habilitada genera ambos avisos.
- [x] Escucha deshabilitada: los cambios de modo aviÃ³n no agregan entradas.
- [x] RotaciÃ³n durante el temporizador: conserva el historial y finaliza el recordatorio.
- [x] Permiso denegado: no cierra la aplicaciÃ³n; conserva el aviso y muestra explicaciÃ³n.
- [x] Cinco pruebas unitarias: control de escucha, recuperación del permiso, temporizador sin duplicados, cancelar/reiniciar e IDs/orden.

## Capturas de la fase base

### 1. Notificaciones distintas en el panel
![Notificaciones](docs/capturas/01-notificaciones.png)
### 2. Recordatorio con cuenta regresiva
![Recordatorio](docs/capturas/02-recordatorio.png)
### 3. Receptor del modo aviÃ³n activo
![Modo aviÃ³n](docs/capturas/03-modo-avion.png)
### 4. Historial ordenado
![Historial](docs/capturas/04-historial.png)
### 5. Permiso denegado sin cierre
![Permiso denegado](docs/capturas/05-permiso-denegado.png)

## Para pensar

1. **Â¿Por quÃ© canal y permiso?** El canal clasifica notificaciones y permite que el usuario configure su importancia desde Android 8. POST_NOTIFICATIONS autoriza su publicaciÃ³n desde Android 13. Sin canal vÃ¡lido no se publica en versiones que lo requieren; sin permiso se registra el aviso en el historial pero no se muestra. Antes de API 33 no existe ese diÃ¡logo de permiso, aunque el usuario puede bloquear notificaciones en ajustes.
2. **Â¿Por quÃ© emitir un evento?** El ViewModel decide y registra el aviso sin depender del sistema Android. La pantalla recibe el evento y el Notificador realiza la operaciÃ³n que necesita Context. StateFlow representa el estado actual; SharedFlow transporta el evento de mostrar.
3. **Â¿QuÃ© ocurre con el mismo ID?** Para la misma aplicaciÃ³n y etiqueta, publicar otra notificaciÃ³n con el mismo ID actualiza la existente. Por eso se usa el ID distinto del aviso.
4. **Â¿Por quÃ© onReceive corto y retirar el receptor?** Se ejecuta en el hilo principal y debe retornar pronto. Solo valida la acciÃ³n y llama al callback. Retirarlo evita registros sobrantes y referencias a pantallas que ya no existen.
5. **Â¿Local o push?** Local para avisos generados por la app o eventos del dispositivo, sin servidor. Push de Firebase cuando el origen es un servidor remoto: por ejemplo, una comunicaciÃ³n del campus enviada a varios estudiantes. Esta fase no integra Firebase.

## LÃ­mites conocidos

El historial estÃ¡ en memoria: resiste rotaciÃ³n mientras se conserva el ViewModel, pero no la muerte del proceso. El temporizador es una corrutina, no una alarma persistente: minimizar no equivale a forzar detenciÃ³n. Si Android destruye el proceso, no se promete entregar el recordatorio. Las notificaciones tambiÃ©n pueden estar bloqueadas a nivel de aplicaciÃ³n o de canal; Notificador devuelve false en esos casos. La fase 2 puede ampliar estas capacidades sin modificar la separaciÃ³n MVVM.
