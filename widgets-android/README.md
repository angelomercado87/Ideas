# Mis Widgets (Android 10 o superior)

- **Agenda:** próximos 7 días de los calendarios sincronizados en el celular.
- **Pendientes:** lee un archivo de texto (ver `pendientes-ejemplo.txt`). Tocar una fila la marca como hecha solo en el celular.

La app no tiene permiso de internet. Se actualiza cada 30 minutos o con el botón del widget.

# Portal CG (módulo `portal`, Android 8 o superior)

App sin permisos que abre el [Portal CG móvil](https://claude.ai/artifact/NVGZcoSKkHJiUag2oXPsU4) con la sesión de Claude del celular (navegador o app de Claude). Mantener presionado el ícono muestra accesos a Panel, Tareas, KPIs y Vademécum.

El contenido vive en claude.ai, no en la APK. Para actualizarlo desde Claude, en la base de datos del artefacto:

- `contenido/aviso`: `titulo`, `texto`, `actualizado` (fecha ISO).
- `contenido/kpis`: `items` (`kpi`, `persp`, `unidad`, `real`, `meta`, `mejor`: alto o bajo), `corte`, `fuente`, `actualizado`, `ejemplo` (poner `false` con cifras reales).
- `contenido/entregables`: `items` (`n`, `cuando`, `resp`), `nota`.

Panel, Tareas y Plan leen una copia de sus artefactos en `privado/panel`, `privado/tareas` y `privado/plan`, visible solo para el dueño y los editores. Cada copia lleva su fecha de corte y se reemplaza al actualizar el original.

Compilar y probar ambas apps: `gradle assembleDebug lintDebug testDebugUnitTest` (requiere Android SDK 35 y Java 17+).
No subir a este repositorio archivos con pendientes reales.
