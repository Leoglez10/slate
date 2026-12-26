# Cómo colaborar

Sencillo tiene un solo objetivo: que una persona que nunca usó un teléfono inteligente pueda llamar sin ayuda. Cada función nueva se mide contra eso, y ante la duda no se agrega.

**Bienvenido:** errores, accesibilidad, textos más claros, y resultados de pruebas en teléfonos reales con adultos mayores.

**Fuera de alcance:** publicidad, analíticas, cuentas, servidores, noticias, widgets, modo quiosco y permisos de accesibilidad.

## Reglas de diseño

- Todo icono lleva texto, y todo texto se entiende sin conocer Android.
- Las pantallas del adulto mayor no se desplazan: lo que no cabe se alcanza con un botón.
- Cada pantalla tiene un botón visible para volver al inicio.
- El texto más grande debe caber en 720 × 1640.
- Un permiso nuevo necesita una razón muy buena.

## Antes de enviar un cambio

```bash
./gradlew lintDebug testDebugUnitTest assembleDebug
ANDROID_SERIAL=emulator-5554 ./gradlew connectedDebugAndroidTest
```

El código y los commits van en inglés, con [Conventional Commits](https://www.conventionalcommits.org). Los textos de la aplicación y la documentación van en español. Si cambia una pantalla, actualice también `web-preview/`.
