# Pruebas

## Comprobado en emulador

Emulador de Android 15 con la pantalla del Moto G06 (720 × 1640, 280 ppp, 4 GB de RAM), el 26 de diciembre de 2026.

**Automáticas:** 17 pruebas unitarias y 9 de interfaz. Cubren la configuración guardada, el PIN, los números, la paginación, el alta de un favorito, el marcador, la recuperación sin PIN y el segundo toque involuntario.

**Manuales:**

| Prueba | Resultado |
|---|---|
| Seleccionar Sencillo como inicio con el botón de la aplicación | Correcto |
| Restaurar la configuración original | Borra los favoritos y conserva el PIN |
| Reiniciar: abre en Sencillo y conserva favoritos, fotografía y colores | Correcto |
| Funcionar sin wifi ni datos | Correcto |
| Elegir un contacto de la agenda sin permiso de contactos | Correcto |
| Elegir una fotografía | Correcto |
| Llamar a un favorito y colgar | Correcto, vuelve al inicio |
| Marcar 911 | Abre el marcador del teléfono con 911 escrito. No se completó la llamada |
| Recibir una llamada y contestarla | Correcto, aparece como aviso superior |
| Abrir las llamadas recientes | Correcto con Teléfono de Google |
| Textos «Muy grande» junto con el texto del sistema aumentado | Sin recortes |
| Restaurar el inicio original | Correcto |
| APK de release minificado: abrir, crear el PIN y agregar favoritos | Correcto |

## Pendiente en el Motorola Moto G06

Nada de esto se ha probado en un teléfono físico.

- [ ] Instalar con ADB y seleccionar Sencillo como inicio.
- [ ] Llamar con una SIM real, y con dos SIM si se usan.
- [ ] Recibir llamadas con la pantalla encendida, apagada y bloqueada.
- [ ] Salir al inicio durante una llamada y comprobar cómo se regresa a ella para colgar.
- [ ] Marcar 911 y comprobar que el marcador muestra el número, **sin completar la llamada**.
- [ ] Llamada de emergencia desde la pantalla de bloqueo.
- [ ] «Recientes» con la aplicación Teléfono de Motorola.
- [ ] WhatsApp, cámara y galería: que aparezcan y se abran. Volver con los tres botones.
- [ ] Reinicio, un día de batería y uso normal con 4 GB de RAM.
- [ ] Recorrido completo con TalkBack.
- [ ] Vibración al tocar.
- [ ] Uso real por un adulto mayor, sin ayuda.
