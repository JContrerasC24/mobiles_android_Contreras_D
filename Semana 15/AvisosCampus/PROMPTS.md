# Registro de asistencia IA — Semana 15

El estudiante autorizó construir ambas fases con IA e indicó que el docente lo permite. Se utilizó **Codex**, no Gemini. Los textos de la primera columna resumen solicitudes reales de esta conversación; no se inventan sesiones con otro asistente. La base se construyó desde cero porque no se proporcionó un ZIP del docente.

| Solicitud / prompt | Respuesta de Codex | Qué se adaptó o descartó | Criterio técnico |
|---|---|---|---|
| Construir AvisosCampus desde cero y publicar cada paso con su commit y push. | Proyecto Compose, contratos MVVM y diez etapas. | No se reutilizó código de semanas anteriores; solo la configuración Gradle compatible. | Respetar los pasos y mantener independiente Semana 15. |
| Mejorar la interfaz y cumplir las mejoras de la rama con IA. | Se propone canal urgente, texto expandido, receptor del cargador y rediseño. | No integrar Firebase: es opcional y requeriría configuración externa. | Tres funciones verificables sin credenciales ni servicios remotos. |
| Aplicar canal urgente para recordatorios (desglose de la solicitud anterior). | El ViewModel marca el evento como urgente; Notificador selecciona el canal. | Se mantiene la elección de importancia fuera de la UI, y el acceso Android fuera del ViewModel. | Separación MVVM; prueba unitaria verifica que solo el recordatorio se emite urgente. |

## Decisiones y correcciones

- La rama mejora-ia ya contenía Semana 12: se integró main mediante merge, sin reset ni force push.
- Un PendingIntent debe ser inmutable; no se usa mutable sin necesidad.
- Se corrigió la apertura de notificaciones con singleTop para evitar otra Activity al volver.
- No se cambia el temporizador a un servicio: la guía exige una corrutina y no promete sobrevivir a muerte del proceso.

## Resultado de las mejoras

- Canal Urgentes: se eligió solo para los recordatorios. Prueba unitaria y verificación del canal/importance en el emulador.
- Texto expandido: BigTextStyle permite leer el mensaje completo de la entrega en el panel del sistema. Verificado en captura real.
- Cargador: receptor con callback corto, interruptor propio y estado en ViewModel. Prueba de conexión, desconexión y desactivación de la escucha.
- Interfaz: tema oscuro azul con acento menta, pasos numerados, tarjetas con borde, botones accesibles y progreso del temporizador. La barra del sistema usa iconos claros.
- Revisión final: siete pruebas unitarias pasan; compilación y lint correctos. Se retiraron dependencias de pruebas instrumentadas no utilizadas que causaban un conflicto de versiones. La comprobación visual y funcional se realizó manualmente en un emulador, no mediante una suite instrumentada.

No se atribuyen estas mejoras a Gemini. Las decisiones de implementación son respuestas a la solicitud general del estudiante; los desgloses no son mensajes adicionales inventados del usuario.
