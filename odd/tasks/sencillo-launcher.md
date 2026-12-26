# Sencillo Launcher

Objective: turn the Slate fork into an extremely simple Spanish launcher for older adults (reference device: Moto G06, 720 × 1640, Android 15).
Branch: `senior-mode`. Delivery: `ask-on-risk`; push, pull request and GitHub Pages need the user's authorization.
Runner: `./gradlew testDebugUnitTest lintDebug assembleDebug`, `./gradlew connectedDebugAndroidTest`.

## Specs

- S1 Home: "Hora grande y legible", "Fecha en español", "Indicador de batería", "Un único botón verde gigantesco con icono de teléfono y texto LLAMAR", "Un botón secundario discreto con el texto Más opciones". "El botón LLAMAR debe ocupar la mayor parte de la pantalla."
- S2 Calls: "Contactos favoritos con fotografía", large names, "Opción para marcar un número manualmente", "Acceso a llamadas recientes", "Botón grande para regresar al inicio". Native telephony only; incoming calls, emergency calls and the original dialer keep working.
- S3 Secondary screen: "Mostrar únicamente las aplicaciones autorizadas": WhatsApp, Cámara, Galería, "Mensajes, opcionalmente". Missing apps are hidden. Large way back. "No obligar al adulto mayor a aprender gestos de navegación."
- S4 Admin behind a PIN: favorites, visible apps, secondary screen on/off, text size, contrast and colors, call confirmation, "Bloquear la edición accidental de la interfaz", "Restaurar la configuración original", Android settings. The owner can always recover control. No kiosk, Device Owner, root or accessibility service.
- S5 Accessibility: Spanish by default, large targets, high contrast, icons with text, TalkBack, optional haptics, no unnecessary animation.
- S6 Web demo in `web-preview/`: phone frame with Moto G06 proportions, home, LLAMAR, fictional contacts, simulated dialer, secondary screen, simulated admin. GitHub Pages "cuando esté autorizado".
- S7 GitHub Actions: wrapper validation, Java and SDK, quality checks, unit tests, `./gradlew assembleDebug`, APK artifact, manual runs. Document https://appetize.io/upload.
- S8 Documentation: ADB install, default launcher, restoring the original launcher. Own package id. MIT license, credits and history preserved.
- S9 Acceptance: section 12 of L1. "Distingue las pruebas realizadas en emulación de las pruebas pendientes en el Motorola físico."

## Tasks

- [x] T1 Baseline build of the untouched fork (S9), inline
- [x] T2 Web demo (S6), inline
- [x] T3 Rename package, remove Slate-only UI, settings model (S4, S8), inline
- [x] T4 Home, calls, dialer, secondary screen (S1, S2, S3, S5), inline
- [x] T5 Admin and PIN (S4), inline
- [x] T6 CI and Pages workflows (S6, S7), inline
- [x] T7 Emulator checks (S9), inline
- [x] T8 Documentation (S7, S8), inline

Design decisions:

- Reused from Slate: `AppLoader`, `LabelCache`, `AppActions`, `LauncherRole`, `PackageChanges`, `readEntries`, the DataStore setup. Removed: freescreen, list, toolbar, wallpapers, icon packs, search.
- No contacts or call log permission. The system contact picker returns one number, the photo comes from the system photo picker, and recent calls open in the phone's own app.
- Only `CALL_PHONE` is requested. Without it, and always for emergency numbers, the call goes through the phone's own dialer.
- Lists for the older adult are paged with a large button instead of scrolling.
- Forgotten PIN: the owner can switch home app or clear the app's data without it.

## Log

### L1 Original request (2026-12-26, verbatim)




# Proyecto: Sencillo Launcher

Actúa como ingeniero senior de Android, arquitecto de software y especialista en accesibilidad y experiencia de usuario para adultos mayores.

## 1. Objetivo

Desarrollar un launcher Android open source extremadamente sencillo para adultos mayores que no saben utilizar smartphones.

La experiencia debe convertir un teléfono Android moderno prácticamente en un teléfono tradicional de llamadas, conservando algunas aplicaciones secundarias opcionales.

Dispositivo objetivo inicial:

- Motorola Moto G06.
- Resolución: 720 × 1640.
- RAM: 4 GB.
- Procesador: MediaTek Helio G81 Extreme.
- Android 15 como plataforma inicial de pruebas.

## 2. Repositorio base

Utiliza como punto de partida el siguiente proyecto:

https://github.com/braniik/slate

Mi perfil de GitHub:

https://github.com/Leoglez10

Realiza un fork del proyecto cuando tengas autorización y acceso a GitHub.

Nombre del proyecto: Sencillo Launcher.

Conserva la licencia MIT, los créditos originales y el historial del proyecto.

Antes de modificar código:

- Audita la arquitectura existente.
- Identifica los componentes reutilizables.
- Revisa dependencias y compatibilidad.
- Compila el proyecto original para establecer una referencia funcional.
- Presenta un plan de implementación.

No reconstruyas innecesariamente funcionalidades que Slate ya resuelve correctamente.

## 3. Stack tecnológico

- Kotlin.
- Jetpack Compose.
- Material 3 adaptado a nuestras necesidades.
- DataStore para configuración persistente.
- Gradle.
- Android SDK.
- ADB.
- GitHub Actions para CI/CD.

Prioriza Android nativo. No utilices Electron, Flutter, WebView ni React Native para la aplicación Android.

No agregues servidores, bases de datos remotas, analíticas ni servicios de autenticación.

## 4. Diseño de la pantalla principal

La interfaz debe ser radicalmente minimalista.

Elementos:

- Hora grande y legible.
- Fecha en español.
- Indicador de batería.
- Un único botón verde gigantesco con icono de teléfono y texto LLAMAR.
- Un botón secundario discreto con el texto Más opciones.

El botón LLAMAR debe ocupar la mayor parte de la pantalla.

No mostrar:

- Cajón de aplicaciones.
- Buscadores.
- Noticias.
- Publicidad.
- Widgets innecesarios.
- Menús complejos.
- Barra de navegación propia innecesaria.

## 5. Pantalla de llamadas

Al pulsar LLAMAR, mostrar:

- Contactos favoritos con fotografía.
- Nombre grande de cada contacto.
- Botones suficientemente amplios para personas con poca precisión motriz.
- Opción para marcar un número manualmente.
- Acceso a llamadas recientes.
- Botón grande para regresar al inicio.

Permitir configurar qué contactos aparecen.

Utiliza las funciones telefónicas nativas de Android. No implementes una infraestructura de telefonía propia.

Conserva el funcionamiento normal de llamadas entrantes, llamadas de emergencia y el marcador original.

## 6. Pantalla secundaria

Accesible mediante un botón visible desde la pantalla principal.

Mostrar únicamente las aplicaciones autorizadas por el usuario administrador.

Inicialmente:

- WhatsApp.
- Cámara.
- Galería.
- Mensajes, opcionalmente.

Las aplicaciones no instaladas deben ocultarse o mostrar un estado comprensible.

Incluir un botón grande para regresar al inicio.

No obligar al adulto mayor a aprender gestos de navegación.

## 7. Modo administrador

Implementar un menú de configuración protegido mediante PIN, destinado a familiares que configuran el teléfono con autorización de su propietario.

Permitir:

- Agregar y eliminar contactos favoritos.
- Seleccionar aplicaciones visibles.
- Activar o desactivar la pantalla secundaria.
- Cambiar el tamaño de los textos.
- Ajustar contraste y colores.
- Configurar si las llamadas requieren confirmación.
- Bloquear la edición accidental de la interfaz.
- Restaurar la configuración original.
- Acceder a los ajustes de Android.

La protección debe evitar cambios accidentales, no impedir que el propietario recupere el control de su teléfono.

No implementar modo kiosco estricto, Device Owner, root ni permisos de accesibilidad invasivos en el MVP.

## 8. Principios de diseño y accesibilidad

- Español como idioma predeterminado.
- Botones de gran tamaño.
- Alto contraste.
- Tipografía legible.
- Iconos acompañados de texto.
- Navegación predecible.
- Compatibilidad con TalkBack.
- Retroalimentación táctil opcional.
- Sin animaciones innecesarias.
- Sin funciones decorativas que distraigan.

Diseñar para usuarios que nunca aprendieron a utilizar un smartphone, no simplemente para usuarios que prefieren el minimalismo.

## 9. Demo web interactiva

Crea una demo independiente en el directorio `web-preview/`.

Debe representar visualmente el launcher dentro de un marco de smartphone con las proporciones del Moto G06.

Debe permitir interactuar con:

- Pantalla principal.
- Botón LLAMAR.
- Contactos ficticios.
- Marcador simulado.
- Pantalla secundaria.
- Configuración de administrador simulada.

Utiliza React y Vite, o una solución estática más sencilla si resulta suficiente.

Publica la demo mediante GitHub Pages cuando esté autorizado.

La demo web es una simulación visual, no un reemplazo de la aplicación Android ni un emulador real.

## 10. Emulación y compilación en la nube

Configura GitHub Actions para:

- Validar el Gradle Wrapper.
- Preparar Java y Android SDK con versiones compatibles.
- Ejecutar comprobaciones de calidad.
- Ejecutar pruebas unitarias.
- Compilar mediante `./gradlew assembleDebug`.
- Publicar el APK como artefacto descargable.
- Permitir compilaciones manuales.

Documenta cómo subir el APK a https://appetize.io/upload para probarlo desde el navegador.

No depender de servicios de pago.

No utilizar contactos, teléfonos ni datos personales reales en la demo web o el emulador remoto.

## 11. Instalación real

Documenta el procedimiento de instalación mediante ADB:

- Activación de depuración USB.
- Verificación con `adb devices`.
- Instalación del APK.
- Selección como launcher predeterminado.
- Restauración del launcher original.

No desinstalar componentes esenciales del sistema Android.

Utiliza un identificador de paquete propio para evitar conflictos con Slate.

## 12. Criterios de aceptación

El MVP estará completo cuando:

- Compile correctamente un APK instalable.
- Pueda seleccionarse como launcher predeterminado.
- Funcione sin conexión a internet.
- Presente un botón de llamadas claramente visible.
- Permita configurar contactos favoritos.
- Permita acceder a aplicaciones secundarias autorizadas.
- Conserve su configuración después de reiniciar.
- No interfiera con llamadas entrantes ni funciones de emergencia.
- Disponga de una demo web interactiva.
- Tenga compilaciones automatizadas en GitHub Actions.

Distingue las pruebas realizadas en emulación de las pruebas pendientes en el Motorola físico.

## 13. Metodología

Trabaja por fases:

1. Auditoría y fork de Slate.
2. Compilación del proyecto original.
3. Diseño y validación de la demo web.
4. Implementación del launcher nativo.
5. Contactos y llamadas.
6. Configuración del administrador.
7. Automatización de compilaciones.
8. Pruebas y documentación.

No te limites a entregar un plan. Implementa el proyecto progresivamente, ejecuta las comprobaciones disponibles y corrige los errores detectados.

Cuando necesites aprobación, credenciales o acceso al dispositivo físico, solicita únicamente lo indispensable.

El resultado debe ser un proyecto open source funcional, mantenible y suficientemente sencillo para que un adulto mayor pueda utilizarlo sin asistencia constante.


### L2 User message (2026-12-26, verbatim excerpt)

> También haría una demo web interactiva del launcher, publicada mediante GitHub Pages. Así puedes modificar el diseño y probarlo ilimitadamente sin gastar minutos de emulación.

> La demo web servirá para probar el diseño, pero las llamadas, el comportamiento como launcher predeterminado y las funciones de emergencia deben validarse en el Motorola real.

### L3 Evidence (2026-12-26)

- T1: untouched fork, `./gradlew test assembleDebug`: 51 tests passed, 63.7 MB debug APK.
- T2: every demo screen walked in a browser, no overflow at normal or largest text. Commit `feat: add interactive web demo`.
- T3 to T5, T7: 17 unit tests and 8 UI tests passed on an Android 15 emulator at 720 × 1640. Manual checks are in `docs/PRUEBAS.md`.
- Found while testing: Google Contacts claims the call log intent and closes silently, so the intent now names the default dialer and carries the call log URI.
- T6: workflows written, not yet run on GitHub. Pages is not enabled. Both wait for the user's authorization to push.
- Pending: everything listed for the physical Moto G06 in `docs/PRUEBAS.md`.
- Independent read-only verification found that a second tap right after "Ver más contactos" could press a contact on the next page. Reproduced with a failing UI test, then fixed. Also fixed: silent taps, numbers with letters, saving during a photo copy, a stale photo while paging, and the missing three-button navigation advice.
- After the fixes: 17 unit tests, 9 UI tests, `lintDebug` and `assembleRelease` pass.
- Native review: due (`high_risk`) but not run. It stops at `managed_assets_outdated` and asks for `gentle-ai sync`, which rewrites the user's global configuration and needs their decision.
- Known limit: more than 2 minutes in the contact or photo picker returns to Home and loses the unsaved favorite.
- Risk: item 5 (CI and dependencies) and item 2 (PIN).
- 2026-12-26: the user authorized pushing, merging into `master` and enabling Pages. CI passed on `master` and `senior-mode` and uploaded the APK artifact; the demo is live at https://leoglez10.github.io/slate/. This supersedes the T6 line above.
- 2026-12-26: the user asked for a signed release and for the demo to show the contact picker. The key lives in `~/.sencillo/`, outside the repository. Release `v0.1.0`.
