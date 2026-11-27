# Bitácora — Mi Cuentas

Registro de todo lo que se ha ido haciendo en la app, en orden cronológico. Está escrita en lenguaje simple para que cualquiera (aunque no sepa programar) entienda qué hay hecho y qué falta.

---

## Información general

- **App:** Mi Cuentas (control de deudas y préstamos personales).
- **Tipo:** App Android (Kotlin con Jetpack Compose). La app web/PWA fue eliminada el 27/11/2026 (sección 19).
- **Moneda:** Colones costarricenses (₡).
- **Idioma de la app:** Español (tuteo).
- **Dispositivos de prueba:** Xiaomi (adb `ffa9a1dd`) y un teléfono nuevo (adb `EAONTC6HIR85VCJB`).
- **Datos guardados:** Base de datos local en el teléfono (Room). Si se inicia sesión con Google, se sincronizan con Firestore (`users/{uid}/debts` y `users/{uid}/loans`). Al desinstalar sin haber iniciado sesión se borran los datos locales.

---

## Cómo compilar e instalar (cada vez que se cambia algo)

1. Compilar: `.\gradlew.bat assembleDebug`
2. Ver teléfono conectado: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices`
3. Instalar: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s <ID_TELEFONO> install -r "app\build\outputs\apk\debug\app-debug.apk"`
4. Abrir la app: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s <ID_TELEFONO> shell am start -n com.marlo.micuentas/.MainActivity`
5. Pruebas unitarias: `.\gradlew.bat testDebugUnitTest`. Pruebas de interfaz: `.\gradlew.bat connectedAndroidTest` (necesita teléfono o emulador conectado).
6. Paquete para Google Play: `.\gradlew.bat bundleRelease` (genera `app\build\outputs\bundle\release\app-release.aab`).
7. Reglas de Firestore: `firebase deploy --only firestore:rules` (se ejecuta desde la raíz del proyecto).

---

## Historial de cambios

### 1. Reestructuración del modelo de deudas (v4)

- Cada deuda puede tener interés **por porcentaje** o **por monto fijo**, aplicado **una sola vez al total de todos los montos**.
- Las **cuotas** son opcionales y dividen el total final (interés incluido).
- Cada monto es un simple importe: solo descripción + monto.
- El total de una deuda = suma de montos + interés (por % o fijo); si hay cuotas, ese total final se divide en N cuotas.
- Base de datos migrada: v2→v3 (agrega interés/cuotas a los montos) y v3→v4 (mueve el interés/cuotas a la deuda y simplifica los montos).

### 2. Moneda en colones (₡)

- Todos los montos, totales, cuotas e intereses se muestran en **colones costarricenses**.
- Formato con locale de Costa Rica (ej. ₡ 12.500).

### 3. Pantalla Home (inicio)

- **Tarjeta de perfil** arriba: foto, nombre, correo, teléfono, ciudad y fecha de nacimiento (solo muestra datos).
- **Tarjeta "Mis deudas"** debajo: verde, lleva a la lista de deudas.
- **Menú de tres líneas** (arriba a la derecha) con:
  - Editar perfil (diálogo).
  - Cambiar foto (elige imagen de la galería).
  - Switch de **Recordatorios** (activa/desactiva las notificaciones; guardado en `ajustes`).
  - Acerca de.
- El menú lateral ocupa el **70%** del ancho de la pantalla.
- La lista de deudas tiene **flecha de retroceso** para volver.

### 4. Historial de deudas pagadas

- Las deudas ahora tienen un campo `fechaFinalizacion` (fecha y hora en que se terminó de pagar). Base de datos v4→v5.
- **Automático:** al registrar un abono, si el saldo llega a ₡0 la deuda se marca como pagada con fecha y hora. Si se borra un abono y el saldo vuelve a quedar pendiente, la deuda se "reabre" sola.
- **"Mis deudas"** ya no muestra deudas pagadas (desaparecen solas).
- **Nueva tarjeta "Historial de deudas"** en la Home (debajo de "Mis deudas").
- **Pantalla de historial:** lista las deudas pagadas con monto y "Pagada el dd/mm/aaaa hh:mm".
- **Detalle de deuda pagada:** muestra banner verde "¡Deuda pagada!" y oculta el botón de agregar abono.
- Las deudas ya pagadas antes de esta versión se migran solas al historial al actualizar.

### 5. Tarjeta "Historial de deudas" con color distintivo

- La tarjeta del historial cambió de color blanco a **ámbar/naranja suave** (con icono y texto en tono marrón oscuro), para diferenciarse de la tarjeta verde "Mis deudas".

### 6. Instalación en el teléfono nuevo

- Se conectó un teléfono nuevo (adb `EAONTC6HIR85VCJB`) y la app se instaló ahí.
- En un teléfono recién instalado todo empieza vacío: perfil, ajustes y deudas.

### 7. Pantalla de saludo (splash) con animación

- Al abrir la app aparece **primero un saludo** antes de la Home.
- Contenido: ícono de billetera verde, el nombre **"Mi Cuentas"** y un mensaje de bienvenida:
  - Si el usuario puso su nombre en el perfil → *"¡Hola, {Nombre}! Bienvenido a tu espacio de cuentas"*.
  - Si no → *"¡Bienvenido! Controlá tus cuentas y deudas"*.
- **Animación:** el contenido aparece con fundido + crecimiento suave en ~1 segundo.
- Después de **2,5 segundos** pasa automáticamente a la Home.
- El botón "atrás" del teléfono no vuelve al saludo.
- Se muestra en **cada apertura** de la app.

### 8. Préstamos (dinero que te deben)

- Nueva tarjeta **"Mis préstamos"** en la Home, junto a "Mis deudas".
- Se pueden crear, editar y ver préstamos con montos, interés (por porcentaje o monto fijo) y cuotas opcionales, igual que las deudas.
- Cada préstamo tiene **cobros** en vez de abonos.
- Nueva tarjeta **"Historial de ganancias"**: muestra los préstamos ya cobrados por completo, con fecha y hora.
- Base de datos migrada: v5→v6 (agrega tablas de préstamos, montos de préstamo y cobros).

### 9. Sincronización con Google / Firebase

- Botón **"Conectar con Google"** en la Home y en el menú lateral; también **"Cerrar sesión Google"**.
- Los datos se suben y bajan de Firestore por usuario: `users/{uid}/debts`, `users/{uid}/loans` y el perfil en `users/{uid}`.
- Si se cambia de cuenta de Google, se limpian los datos locales y se bajan los de la cuenta nueva.
- El perfil y el switch de recordatorios también se sincronizan con la nube.
- Los datos locales siguen disponibles sin internet; los cambios se suben cuando vuelve la conexión.

### 10. App web (PWA)

- Nueva carpeta `web`: React + Vite + Firebase, instalable como aplicación (PWA con actualización automática).
- Inicio de sesión con Google y las mismas colecciones de Firestore que Android.
- Pantallas de deudas, préstamos, formularios, detalle, movimientos e historiales.
- Misma moneda (₡) e idioma que la app Android.
- Se genera con `npm run build` dentro de `web`.
- Publicada en **Firebase Hosting**: https://micuentas-cr-2026.web.app (proyecto `micuentas-cr-2026`, archivos `web/firebase.json` y `web/.firebaserc`).
- Reglas de seguridad en `web/firestore.rules`: cada usuario solo puede leer y escribir su propio `users/{uid}` y sus subcolecciones. Confirmado desplegado: la regla activa en Firebase coincide exactamente con el archivo local.

### 11. Revisión y documentación del proyecto (24/11/2026)

- Se revisó el código completo: Android y web compilan correctamente.
- Se actualiza esta bitácora para que coincida con lo que realmente tiene el proyecto.
- Se inicia el control de versiones Git con el estado actual.

### 12. Inicio de sesión obligatorio (24/11/2026)

- Después del saludo, la app muestra una pantalla de acceso con el botón **"Continuar con Google"**, igual que la app web.
- Si ya hay una cuenta de Google activa, se entra directo a la Home.
- Al tocar **"Cerrar sesión Google"** se cierra la sesión, se limpian los datos locales y la app vuelve a la pantalla de acceso.
- El botón "atrás" ya no devuelve a la Home después de cerrar sesión.
- Esto reemplaza el modo de uso local sin cuenta.
- Se agregó un detector de estado de FirebaseAuth para que la sesión guardada se reconozca siempre al abrir la app.

### 13. Publicación, versión, pruebas y optimización (24/11/2026)

- **Web publicada:** se ejecutó `firebase deploy --only hosting --project micuentas-cr-2026` desde `web`. Quedó online en https://micuentas-cr-2026.web.app.
- **Reglas Firestore verificadas:** la regla activa (`releases/cloud.firestore`) coincide con `web/firestore.rules`. Cada usuario solo ve/escribe su propio `users/{uid}`. (El ruleset se actualizó en la revisión de seguridad; ver sección 14.)
- **Versión Android subida:** `versionCode = 2` y `versionName = "1.1"`. Instalado en el teléfono `ffa9a1dd` y verificado con `dumpsys package`.
- **Pruebas automatizadas nuevas:**
  - Android: 6 pruebas unitarias (`FormatosTest.kt`) ejecutadas con `.\gradlew.bat testDebugUnitTest`.
  - Web: 12 pruebas con Vitest (`formatos.test.ts` y `types.test.ts`) ejecutadas con `npm test`.
- **Bundle web optimizado:** el archivo único de 777 kB se dividió en `firebase` (464 kB), `react` (263 kB), `iconos` (9,5 kB) y app (40 kB). Ya no aparece la advertencia de tamaño.
- **Dependencias auditadas:** `npm audit` reporta 0 vulnerabilidades. Se fijaron versiones corregidas de `@grpc/grpc-js`, `glob` y `minimatch` mediante `overrides` en `web/package.json`, sin cambiar la API de Firebase.

### 14. Revisión de seguridad (24/11/2026)

**Lo que se revisó:** permisos y manifiesto de Android, reglas de Firestore, autenticación, almacenamiento local, código web en busca de XSS/eval/localStorage, dependencias y cabeceras del sitio publicado.

**Problemas encontrados y corregidos:**

- Android tenía `allowBackup="true"`: cualquier copia de seguridad (Google Drive o `adb backup`) podía sacar la base de datos con deudas y préstamos. Ahora es `allowBackup="false"` y además `usesCleartextTraffic="false"`. Verificado dentro del APK con `aapt dump xmltree` (`0x0` en ambos).
- La URL de foto de perfil en Firestore aceptaba cualquier texto. Ahora solo permite cadena vacía o URL `https://`.
- La web no tenía cabeceras de seguridad. Se agregaron en `web/firebase.json` y se verificaron en el sitio en vivo:
  - `Content-Security-Policy` (scripts solo propios + dominios de Google, sin `eval` ni `unsafe-inline` para scripts).
  - `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`, `Permissions-Policy` y HSTS (este último ya lo daba Firebase).
  - Cache inmutable para `js/css/imágenes` y `no-store` para `sw.js` (evita service worker obsoleto).
- Los formularios web no limitaban la longitud de descripción/nota; ahora usan `maxLength` (150 y 300) para coincidir con lo que acepta la app Android.
- Se intentó validar cada elemento de las listas `montos`/`movimientos` en las reglas, pero **Firestore Rules no soporta recorrer listas** (no existe `list.all`). Se mantuvo la validación de cantidad de elementos y se reforzó la validación en las apps. El riesgo es bajo porque solo el dueño del documento puede escribir.

**Verificaciones posteriores:**

- Reglas compiladas y desplegadas: `firestore.rules compiled successfully` y `Deploy complete!`. La regla activa vuelve a coincidir exactamente con el archivo local (ruleset `5e557a0d-0e77-4588-a3e6-6b7a89a91d52`).
- Cabeceras comprobadas con `curl -I` contra `https://micuentas-cr-2026.web.app`.
- La web se abrió con Edge en modo headless: el JavaScript se ejecutó y no aparecieron violaciones de CSP.
- Android vuelve a compilar, pasa las 6 pruebas y se instaló en `ffa9a1dd` sin cambios de versión.
- No se encontraron `eval`, `innerHTML`, `dangerouslySetInnerHTML`, `localStorage`, `http://` dentro del código de la app, ni registros (`Log`) con datos personales.
- `npm audit` sigue en 0 vulnerabilidades.

**Puntos que no se pueden confirmar solo con código (revisar en la consola de Firebase):**

- Restricciones de las claves de API: limitar la clave web a los referenciadores `micuentas-cr-2026.web.app` y `localhost`, y la clave de Android a la huella SHA-1 de la app. No se pudo consultar con el token disponible (la API devolvió 404).
- Dominios autorizados de Firebase Auth: dejar solo `micuentas-cr-2026.firebaseapp.com`, `micuentas-cr-2026.web.app` y `localhost`.
- Activar **App Check** para Firestore/Auth si se quiere un nivel superior contra abuso desde apps falsificadas.
- La base de datos local de Room queda en almacenamiento privado de la app; si se requiere cifrado en reposo por normativa legal, habría que agregar SQLCipher.

*Nota:* esto es una revisión técnica de seguridad. La conformidad legal completa (por ejemplo, Ley de Protección de Datos) también depende de políticas de privacidad, consentimiento y retención de datos, que no están en el código.

### 15. Cierre de la jornada (24/11/2026)

- Se da por terminado el trabajo del día. Todo lo hecho quedó probado, desplegado y documentado.
- **Estado final:** app Android v2 (1.1) instalada y funcionando en `ffa9a1dd`; app web publicada en https://micuentas-cr-2026.web.app con reglas y cabeceras de seguridad activas; acceso obligatorio con Google en Android y web; sincronización por usuario en Firestore.
- **Pruebas:** 18 en total (6 de Android + 12 de web), todas pasando. `npm audit` reporta 0 vulnerabilidades.
- **Commits del día:**
  - `33998fe` — Estado inicial: Android, web PWA y sincronizacion Firebase.
  - `4871b4e` — Login obligatorio con Google al abrir y al cerrar sesion.
  - `472f84a` — Publicar web, subir version Android, agregar pruebas y optimizar bundle.
  - `c18c88d` — Revision de seguridad: backup, reglas Firestore y cabeceras web.
- El repositorio queda limpio, sin cambios sin confirmar.
- **Al retomar:** ver los puntos pendientes de consola de la sección 14 (claves de API, dominios autorizados y App Check), y las ideas futuras del estado final.

### 16. Firma propia y paquete para Google Play (27/11/2026)

- Se generó una **keystore de lanzamiento** en `signing\micuentas-release.jks` (alias `micuentas`, RSA 2048, vigencia 10 000 días).
- La carpeta `signing` está excluida de Git. La contraseña quedó en `signing\credenciales.txt` y en `local.properties` (también excluido). **Hay que guardar esa carpeta en un lugar seguro**: si se pierde, ya no se podrá actualizar la app en Play Store con la misma firma.
- Huella **SHA-1 del certificado de lanzamiento**: `CCDD43002D4B774714BF6600556B252BE10EE654`. La huella de depuración (`d94219e0a47474127f0beb19dd12de354138269f`) sigue vigente para las pruebas.
- `app\build.gradle.kts` lee la keystore desde `local.properties` (o variables de entorno `MICUENTAS_*`) y firma solo el build `release`. Si no hay keystore, el proyecto sigue compilando.
- Versión subida a **versionCode 3 / versionName "1.2"**.
- Generados y verificados: `app\build\outputs\bundle\release\app-release.aab` (para Play) y `app\build\outputs\apk\release\app-release.apk`. `apksigner` confirma que el APK está firmado con la huella `ccdd...`.
- **Paso manual pendiente:** en Firebase Console, agregar la huella SHA-1 de lanzamiento a la app Android (Project settings → Your apps → Add fingerprint). Sin eso, el **inicio de sesión con Google fallará en la versión firmada**. Si se activa Play App Signing, también hay que agregar la huella del certificado que Google indique en Play Console.

### 17. Pruebas de interfaz (27/11/2026)

> **Nota:** la parte web de esta sección quedó sin efecto el mismo día al eliminarse la app web (sección 19). Se conserva como historial.

- **Web:** se agregaron `@testing-library/react`, `user-event`, `jest-dom` y `jsdom`; `vitest.config.ts` usa entorno `jsdom` y acepta `.test.ts` y `.test.tsx`.
  - Pruebas nuevas: navegación y guardia de sesión de `App.tsx` (16), tarjetas y perfil de `HomePage` (6) y pantalla de acceso (3).
  - Se agregaron `aria-label` a las cuatro tarjetas de la Home para que sean accesibles y comprobables.
  - Total web: **37 pruebas**, todas pasando con `npm test`.
- **Android:** se agregaron dependencias de Compose Testing.
  - 3 pruebas unitarias de las rutas (`RutasTest.kt`) → total Android local: **9 pruebas**, pasando con `.\gradlew.bat testDebugUnitTest`.
  - 4 pruebas de interfaz del saludo (`PantallaSaludoTest.kt`): texto, saludo con/sin nombre y avance tras la animación.
  - Las pruebas instrumentadas **compilan** (`assembleDebugAndroidTest`) pero **no se ejecutaron** porque no hay teléfono ni emulador conectado en este momento. Para correrlas: conectar el teléfono y ejecutar `.\gradlew.bat connectedAndroidTest`.

### 18. Consola de Firebase y App Check (27/11/2026)

> **Nota:** lo relativo a la web quedó sin efecto el mismo día (sección 19). Lo de Android sigue vigente.

- **Dominios autorizados de Firebase Auth:** ahora son solo `micuentas-cr-2026.firebaseapp.com`, `micuentas-cr-2026.web.app` y `localhost` (antes faltaba `localhost`, así que el desarrollo local no podía iniciar sesión).
- **Clave web:** restringida a los referenciadores `https://micuentas-cr-2026.web.app/*`, `https://micuentas-cr-2026.firebaseapp.com/*`, `http://localhost/*` y `http://127.0.0.1/*`.
- **Clave Android:** restringida al paquete `com.marlo.micuentas` con las dos huellas SHA-1 (depuración y lanzamiento).
- **App Check preparado (sin exijirlo todavía):**
  - Activadas las APIs `firebaseappcheck`, `playintegrity` y `recaptchaenterprise`.
  - Creada una clave **reCAPTCHA Enterprise** para la web (sitios `micuentas-cr-2026.web.app`, `micuentas-cr-2026.firebaseapp.com` y `localhost`, modo score) y registrada en la configuración de App Check de la app web.
  - Configurado Play Integrity para la app Android (tokens de 1 hora).
  - Android usa el proveedor de depuración en builds `debug` y Play Integrity en `release` (archivos `AppCheckInitializer.kt` por variante).
  - Web inicializa App Check desde `web\src\firebase.ts` y la CSP de Hosting permite los scripts/frames de reCAPTCHA. Web vuelto a publicar y cabecera verificada en el sitio en vivo.
  - **La verificación obligatoria (enforcement) NO está activada a propósito.** Si se activara ahora, la app de depuración quedaría sin acceso hasta registrar su token de depuración, y la versión firmada necesita que Play Integrity esté vinculada desde Play Console. Los servicios siguen en modo observación (`UNENFORCED`).
  - Para activarla más adelante: 1) registrar el token de depuración que muestra Android Studio en logcat, 2) publicar/vincular la app en Play Console para Play Integrity, 3) comprobar en Firebase Console que lleguen tokens, y 4) recién entonces poner `enforcementMode` en `ENFORCED` para `firestore.googleapis.com` e `identitytoolkit.googleapis.com`.

### 19. Solo Android: web eliminada y paquete listo para Play (27/11/2026)

- Por decisión del usuario se **eliminó la app web por completo**; el proyecto queda solo con la app Android.
- **Eliminado del repositorio:** toda la carpeta `web\` (código, pruebas, PWA y configuración de Hosting). Las reglas de Firestore se movieron a la raíz (`firestore.rules` y `firestore.indexes.json`) porque Android sigue usando Firestore; se crearon `firebase.json` y `.firebaserc` en la raíz solo con Firestore y la configuración de Google Sign-In.
- **Eliminado de Firebase:** app web (`1:314306530879:web:19d4930bf6fa137d0ef28a`, dada de baja; borrado definitivo el 27/12/2026), clave de API del navegador, clave de reCAPTCHA Enterprise de la web y dominios de Auth `micuentas-cr-2026.web.app` y `localhost`. Hosting desactivado: `https://micuentas-cr-2026.web.app` responde 404. Dominio autorizado restante: `micuentas-cr-2026.firebaseapp.com`.
- **App Check web retirado**; se conserva Play Integrity para Android (sin verificación obligatoria).
- Las reglas de Firestore se vuelven a desplegar desde la raíz y compilan correctamente (`firebase deploy --only firestore:rules`).
- **Play Store:** `compileSdk` y `targetSdk` subidos a **36** (lo exige Google desde el 31/08/2026) y AGP actualizado a **8.9.2** (compatible con API 36). Verificado: 9 pruebas unitarias, 4 pruebas Compose compiladas y AAB/APK release firmados regenerados.
- **Monetización:** la app será de **pago en Google Play**. No se agregó código de compra: Play gestiona el cobro y la licencia al configurar el precio en Play Console (ya no hay web que bloquear).
- **Pendiente en Play Console (manual):** crear la app con el paquete `com.marlo.micuentas`, subir `app-release.aab`, poner precio, aceptar Play App Signing, agregar en Firebase la huella que indique Play (y la propia `CCDD...`) para Google Sign-In (**hecho el 27/11/2026, ver sección 27**), completar ficha/íconos/descripción/clasificación/Seguridad de datos/política de privacidad. Si la cuenta es personal creada después del 13/11/2023: test cerrado con al menos 12 testers durante 14 días antes de pedir producción. Como el acceso con Google es obligatorio, entregar una cuenta de prueba al revisor.

### 20. Política de privacidad para Play Console (27/11/2026)

- Se creó `POLITICA_DE_PRIVACIDAD.md` (fuente editable) y `legal\politica-de-privacidad.html` (lista para publicar tal cual).
- Describe los datos de Firebase Auth/Firestore, App Check, los permisos `INTERNET` y `POST_NOTIFICATIONS`, y el correo de contacto `marlonblanco80@gmail.com`.
- **Publicada el 27/11/2026:** https://micuentas-privacidad.web.app (sitio nuevo de Firebase Hosting `micuentas-privacidad`, creado solo para esta página). Devuelve HTTP 200 con la política completa y cabeceras de seguridad; la web de la app eliminada sigue en HTTP 404.
- Esa es la URL que se debe pegar en **Play Console → Política de privacidad**. El contenido se sirve desde `legal\public\index.html` (copia de `legal\politica-de-privacidad.html`); `firebase.json` incluye el sitio `micuentas-privacidad` y nada más de Hosting. Para actualizarla: editar el HTML, copiarlo a `legal\public\index.html` y ejecutar `firebase deploy --only hosting:micuentas-privacidad --project micuentas-cr-2026`.
- **Requisito adicional de Play:** si la app permite crear cuenta, hay que ofrecer eliminación de cuenta dentro de la app y en una URL pública; hoy solo está la opción por correo. Queda pendiente de implementar.

### 21. Política de privacidad dentro de la app (27/11/2026)

- A petición del usuario se agregó el enlace a la política dentro de la app Android, además de la URL de Play Console.
- `HomeScreen.kt` tiene una opción **"Política de privacidad"** en el menú lateral (junto a "Acerca de") que abre https://micuentas-privacidad.web.app con el navegador del teléfono (`Intent.ACTION_VIEW`).
- El cuadro **"Acerca de"** también incluye un enlace **"Ver política de privacidad"**. Aprovechando ese cambio se corrigió la versión mostrada de 1.0.0 a **1.2**, que coincide con `versionName`.
- Si no hay navegador instalado, se muestra un aviso (`ActivityNotFoundException`) en vez de cerrar la app.
- Verificado: 9 pruebas unitarias sin fallos, 4 pruebas Compose compiladas, AAB y APK release firmados regenerados con la misma huella `CCDD...`.

### 22. Eliminación de cuenta para Google Play y versión 1.3 (27/11/2026)

- Se cubrió el requisito pendiente de la sección 20: Google Play exige borrado de cuenta **dentro de la app y en una URL pública** cuando hay inicio de sesión (aunque sea con Google).
- **Dentro de la app:** nueva opción **"Eliminar mi cuenta"** en el menú lateral de la Home (junto a "Cerrar sesión Google"). Muestra una advertencia clara e irreversible y pide **confirmar la identidad con Google** (Firebase exige un login reciente para `user.delete()`). Luego `CloudSyncManager.eliminarCuenta()` borra, en este orden: documentos de `users/{uid}/debts` y `users/{uid}/loans`, el documento `users/{uid}`, la cuenta de Firebase Auth y, por último, los datos locales (Room, `perfil`, `ajustes`, `cloud_sync_map` y la foto de perfil). Si falla algo en la nube, la cuenta no se borra y se muestra el error para reintentar.
- **En la web:** nueva página pública `legal\public\eliminar-cuenta.html`, publicada en https://micuentas-privacidad.web.app/eliminar-cuenta.html. Explica las dos formas de eliminar, nombra la app y al responsable, ofrece un enlace `mailto:` con asunto preparado y detalla qué datos se borran. Es la URL que se debe pegar en **Play Console → Seguridad de datos / Solicitudes de eliminación de datos**.
- Se actualizaron la política en `POLITICA_DE_PRIVACIDAD.md`, `legal\politica-de-privacidad.html` y su copia publicada `legal\public\index.html` con ambas vías de eliminación y la conservación (solo el correo de la solicitud).
- Versión subida a **versionCode 4 / versionName "1.3"**; el cuadro "Acerca de" muestra 1.3.
- Ícono para la ficha de Play: `ic_launcher-playstore.png` (512×512), listo para subir en Play Console.

### 23. Correcciones de calidad de Play: R8 y borde a borde (27/11/2026)

- Play Console marcó dos avisos en el código de versión 4: "optimización del código DEX por debajo del umbral (ofuscación 0 %)" y "la pantalla de borde a borde puede no mostrarse para todos los usuarios".
- **Ofuscación:** `app\build.gradle.kts` ahora tiene `isMinifyEnabled = true` solo en `release`. Se genera `app\build\outputs\mapping\release\mapping.txt`, que hay que subir a Play Console en la sección de desofuscación de esta versión. Las librerías usadas traen sus reglas `consumer` y la app no serializa modelos por reflexión, así que `proguard-rules.pro` solo documenta el proceso.
- **Borde a borde:** `MainActivity` ya llamaba `enableEdgeToEdge()`; se agregó además `WindowCompat.setDecorFitsSystemWindows(window, false)` de forma explícita antes de esa llamada, para que el escáner de Play detecte la activación. Se agregó `android:windowSoftInputMode="adjustResize"` para que el teclado no tape los formularios. La UI ya usaba `Scaffold`/`TopAppBar`/`ModalDrawerSheet` de Material 3, que aplican las inserciones automáticamente, y las pantallas de saludo y acceso centran su contenido.
- Versión subida a **versionCode 5 / versionName "1.4"**; el cuadro "Acerca de" muestra 1.4.
- Verificación: build de lanzamiento con R8, pruebas unitarias y AAB/APK firmados regenerados con la misma huella `CCDD...`. Falta la comprobación visual en un teléfono con Android 15/16 (gestos y 3 botones).

### 24. Símbolos de depuración nativos (27/11/2026)

- Play también advirtió que el bundle contiene código nativo sin símbolos. El único `.so` es `libandroidx.graphics.path.so`, incluido ya compilado y **strippeado** por la dependencia `androidx.graphics:graphics-path:1.0.1`; no hay código nativo propio ni fuentes para generar una tabla de símbolos real.
- Se probó `android.defaultConfig.ndk.debugSymbolLevel = "FULL"`, pero Gradle terminó con `mergeReleaseNativeDebugMetadata NO-SOURCE` y no añadió nada al AAB, así que se revirtió esa opción.
- Se generó `app\build\outputs\native-debug-symbols\release\native-debug-symbols.zip` con las cuatro copias `merged_native_libs` en carpetas por ABI. Los build-ID coinciden exactamente con los `.so` del AAB (`a7846ae0…`, `fa98a997…`, `56b3f97a…`, `f3e82b0a…`). El ZIP pesa 19 KB y es el que hay que subir en el apartado de símbolos de la versión 5.
- Aclaración: como la librería de Google no trae nombres de funciones internos, el archivo permite a Play asociar direcciones por build-ID pero no muestra nombres de métodos propios. La advertencia debería limpiarse al subirlo; no bloqueaba la publicación.

### 25. Versión 6 (1.5) para publicación (27/11/2026)

- El usuario confirmó que la versión 5 ya fue enviada a Play, así que no se podía reemplazar su artefacto. Se creó una release nueva con **versionCode 6 / versionName "1.5"** y el cuadro "Acerca de" muestra 1.5.
- Se regeneró todo desde cero: AAB firmado, APK release, `mapping.txt` de R8 y `native-debug-symbols.zip`. Los build-ID del ZIP vuelven a coincidir con los cuatro `.so` del AAB.
- Verificación: compilación limpia exitosa, 9/9 pruebas unitarias, huella de firma `CCDD...` sin cambios.
- Para Play Console hay que subir, en esta nueva release: AAB, `mapping.txt` y `native-debug-symbols.zip`.

### 26. Incidencia: Error de Google 10 en la app descargada de Play (27/11/2026)

- Un usuario que instaló la app desde Play reportó `Error de Google (10)` al iniciar sesión. El código 10 es `DEVELOPER_ERROR` de Google Sign-In, casi siempre por SHA-1 no registrado.
- Revisión local: `app\google-services.json` solo contiene la huella del keystore de depuración `D9:42:19:E0:A4:74:74:12:7F:0B:EB:19:DD:12:DE:35:41:38:26:9F` (`client_type: 1`). La huella de lanzamiento `CC:DD:43:...` está en `signing\huella.txt` pero **no aparece en `google-services.json`**.
- Causa probable: ni la clave de carga (`CCDD...`) ni la clave de firma de Play App Signing están dadas de alta en Firebase. Las compilaciones locales de debug funcionan; el APK/AAB de Play se firma con otra clave y Google rechaza el `idToken`.
- Solución pendiente (del lado de Firebase/Play Console, no requiere cambiar código): en Firebase → Configuración del proyecto → app Android `com.marlo.micuentas` → Huellas de certificados, agregar la SHA-1 de **Play App Signing** (Play Console → Configuración → Integridad de la app) y la SHA-1 de carga `CCDD...`. Luego descargar el nuevo `google-services.json` para futuros builds.
- El `client_type: 3` (web) actual es `314306530879-ikn8nrfq21ihqa7bqtnqv3hlubc6ae7l.apps.googleusercontent.com`. Si se mantiene igual, la app ya instalada debería empezar a funcionar sin subir una versión nueva.
- Play Console muestra firma híbrida poscuántica. El usuario proporcionó estas huellas de la **clave de firma de la app**:
  - Clave clásica SHA-1: `16:B1:BE:BA:2E:94:66:6B:15:B5:86:F1:10:4A:00:79:17:8F:F1:ED`
  - Clave clásica SHA-256: `19:73:25:47:1C:1D:B7:58:CC:83:BF:39:63:9D:94:5B:35:0C:ED:5E:63:C8:E6:54:11:BD:4F:CA:F0:D7:F2:71`
  - Clave PQC SHA-1: `F8:E8:62:6E:5A:80:A5:81:F3:51:08:0F:2D:4A:58:8A:49:5B:66:F9`
  - Clave PQC SHA-256: `26:BD:6E:A8:B0:57:BD:DD:F6:52:18:F7:98:E5:71:CF:84:6E:61:00:B9:AF:AF:B3:C3:78:99:93:F5:2C:F3:B4`
- Recomendación: registrar en Firebase las dos SHA-1 anteriores más la de carga `CCDD...`; agregar también las SHA-256 si el proveedor o el formulario lo permite. Así se cubren dispositivos que usan clave clásica y dispositivos que usan clave poscuántica.
- **Resuelto el 27/11/2026: ver sección 27.**

### 27. Huellas SHA-1 en Firebase y configuración actualizada (27/11/2026)

- El usuario estaba agregando en Firebase las **3 SHA-1** recomendadas en la sección 26 y se le cerró la consola antes de copiar la última. Se recuperaron todas de esta bitácora (sección 26) y de `signing\huella.txt` (certificado de carga), sin necesidad de generar nada de nuevo.
- Comparación con lo que ya aparecía en Firebase → Configuración del proyecto → app Android `com.marlo.micuentas` → Huellas digitales del certificado:
  - `d9:42:19:e0:a4:74:74:12:7f:0b:eb:19:dd:12:de:35:41:38:26:9f` — SHA-1 de **depuración**, ya presente.
  - `16:b1:be:ba:2e:94:66:6b:15:b5:86:f1:10:4a:00:79:17:8f:f1:ed` — SHA-1 de la firma clásica de Play, ya presente.
  - `f8:e8:62:6e:5a:80:a5:81:f3:51:08:0f:2d:4a:58:8a:49:5b:66:f9` — SHA-1 de la firma PQC (poscuántica) de Play, ya presente.
  - `65:a7:8a:5c:52:9e:d0:8a:db:a0:58:9f:90:f8:c2:b1:a8:15:24:bd:7b:9e:0d:5e:61:83:06:70:00:66:3b:c6` — SHA-256 **del certificado de depuración** (comprobada con `keytool` sobre `debug.keystore`). Era un dato extra: no sustituye a la huella de carga.
  - **Faltaba:** `cc:dd:43:00:2d:4b:77:47:14:bf:66:00:55:6b:25:2b:e1:0e:e6:54`, SHA-1 del certificado de carga `signing\micuentas-release.jks`. El usuario la agregó manualmente en Firebase.
  - SHA-256 de carga calculada con `keytool`, por si se quiere agregar también: `4B:A8:2F:AD:A2:63:AC:2C:B2:8C:AB:88:53:ED:D8:97:7D:78:75:CF:4B:D7:42:73:3B:83:20:10:2C:C0:D6:E3`. La versión sin dos puntos ni guiones (`CCDD43002D4B774714BF6600556B252BE10EE654`) sigue en `signing\huella.txt`.
- **Nuevo `google-services.json`:** descargado con `firebase apps:sdkconfig ANDROID 1:314306530879:android:f164bef23bea00210ef28a --project micuentas-cr-2026` (Firebase CLI 15.18.0, sesión iniciada como `marlonblanco80@gmail.com`) y copiado a `app\google-services.json`. Ahora trae 4 entradas `client_type: 1` (las cuatro SHA-1) más el `client_type: 3` de siempre. El ID de cliente web (`314306530879-ikn8nrfq21ihqa7bqtnqv3hlubc6ae7l.apps.googleusercontent.com`) y la API key **no cambiaron**, por lo que la app ya instalada no necesita una versión nueva.
- **Recompilación:** `.\gradlew.bat bundleRelease assembleRelease` → `BUILD SUCCESSFUL`. El plugin de Google Services regeneró `app\build\generated\res\processReleaseGoogleServices\values\values.xml`, pero como `default_web_client_id` sigue siendo el mismo, `packageReleaseBundle` y `packageRelease` quedaron `UP-TO-DATE`: el AAB y el APK release son idénticos a los de la versión 6. **No hay que subir una nueva versión a Play** para corregir el Error 10.
- **Pendiente de verificación manual:** no se pudo probar el inicio de sesión porque `adb devices` no mostró ningún teléfono ni emulador conectado. Con un dispositivo conectado: abrir la app instalada desde Play (`adb shell am start -n com.marlo.micuentas/.MainActivity`), tocar **"Continuar con Google"** y confirmar que ya no aparece `Error de Google (10)`; opcionalmente revisar `logcat` buscando `DEVELOPER_ERROR`.
- Nota: en este paso se modificaron `app\google-services.json` y esta bitácora; los demás archivos que aparecen cambiados en Git son trabajos anteriores y no se tocaron.

### 28. Versión 7 (1.6) para Google Play (27/11/2026)

- A pedido del usuario se preparó una **actualización nueva** para subir a Play Console. En `app\build.gradle.kts`: `versionCode = 7` y `versionName = "1.6"`. El cuadro "Acerca de" (`HomeScreen.kt`) muestra **Versión 1.6**.
- Compilación: `.\gradlew.bat bundleRelease assembleRelease testDebugUnitTest` → `BUILD SUCCESSFUL` (84 tareas, 34 ejecutadas). Solo aparecen advertencias ya conocidas de elementos deprecados (`GoogleSignIn` e iconos de Material), no errores.
- Pruebas: **9/9** pruebas unitarias sin fallos. Las 4 pruebas Compose no se ejecutaron porque no hay teléfono ni emulador conectado (ver sección 17).
- Artefactos regenerados:
  - `app\build\outputs\bundle\release\app-release.aab` (6,4 MB): el archivo que se sube a Play.
  - `app\build\outputs\apk\release\app-release.apk`: verificado con `aapt` como `versionCode='7'`, `versionName='1.6'`, paquete `com.marlo.micuentas`, `targetSdk=36`.
  - `app\build\outputs\mapping\release\mapping.txt` (44 MB): para desofuscación de R8 en Play Console.
  - `app\build\outputs\native-debug-symbols\release\native-debug-symbols.zip` (19 KB): regenerado con las cuatro ABI (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`). Los SHA-256 de los `.so` coinciden exactamente con los incluidos en el AAB.
- Firma verificada con `apksigner`: SHA-1 `ccdd43002d4b774714bf6600556b252be10ee654` y SHA-256 `4ba82fada263ac2cb28cab8853edd8977d7875cf4bd742733b8320102cc0d6e3`. Es la misma keystore de siempre (`signing\micuentas-release.jks`).
- El `google-services.json` incluye las cuatro SHA-1 (sección 27), así que Google Sign-In queda cubierto tanto en la versión firmada localmente como en la de Play App Signing.
- Texto sugerido para el campo **"¿Qué hay de nuevo?"** de Play Console: *"Versión 1.6: corrige el inicio de sesión con Google en la app descargada de Play y actualiza la información de la app."* (**sustituido** por el texto de la v8 en la sección 30).
- **Pendiente en Play Console (histórico, ya sustituido):** crear la release de la versión 7, subir el AAB, `mapping.txt` y el ZIP de símbolos, y completar el resto de la ficha (sección 19). Después, probar el login con la cuenta de prueba. La v7 fue reemplazada por la v9 (sección 31) y el login ya quedó verificado (secciones 32 y 33).

### 29. Diagnóstico: el Error 10 sigue después de registrar las huellas (27/11/2026)

- El usuario reportó que, aún con las cuatro SHA-1 dadas de alta y el `google-services.json` nuevo, el inicio de sesión en la app descargada de Play sigue mostrando **Error de Google (10)** (`DEVELOPER_ERROR`).
- El código está descartado: `LoginScreen.kt` y `HomeScreen.kt` usan `requestIdToken(getString(R.string.default_web_client_id))`, que apunta al client ID web `314306530879-ikn8nrfq21ihqa7bqtnqv3hlubc6ae7l`, sin cambios. Firebase/Google Cloud ya contiene las cuatro SHA-1 (verificado descargando la configuración con Firebase CLI).
- **Causa más probable:** Play App Signing con firma híbrida *quantum-ready* usa **tres** certificados, no dos (la ayuda oficial de Play dice expresamente que hay que copiar las huellas de tres claves: la nueva clásica, la PQC y la clásica anterior para dispositivos con Android 16 o menos). En la sección 26 solo se registraron dos huellas de Play (`16:B1...` clásica y `F8:E8...` PQC). Falta la **"Previous app signing key"**, que es con la que Play firma el APK que reciben los teléfonos con Android ≤ 16 — justo el tipo de dispositivo donde falla el login.
- **Pasos pendientes (se hacen en consolas, no en código):**
  1. Play Console → app → **Protected with Play** (o **Test and release → App integrity**) → **Manage Play app signing** → sección **App signing key** → desplazarse hasta **"Previous app signing keys"** y copiar su **SHA-1** (y **SHA-256** si aparece).
  2. Firebase Console → Project settings → app Android `com.marlo.micuentas` → **Add fingerprint** → pegar esa SHA-1. Repetir con la SHA-256.
  3. De paso, agregar también las SHA-256 de las dos claves de Play ya registradas, que están en la sección 26:
     - Clásica: `19:73:25:47:1C:1D:B7:58:CC:83:BF:39:63:9D:94:5B:35:0C:ED:5E:63:C8:E6:54:11:BD:4F:CA:F0:D7:F2:71`
     - PQC: `26:BD:6E:A8:B0:57:BD:DD:F6:52:18:F7:98:E5:71:CF:84:6E:61:00:B9:AF:AF:B3:C3:78:99:93:F5:2C:F3:B4`
  4. Descargar de nuevo el `google-services.json` (se hace con Firebase CLI) y recompilar la v7 para dejar el proyecto consistente.
  5. Volver a probar en el dispositivo del usuario. Si persiste, capturar `logcat` mientras se toca el botón de login y buscar `"This android application is not registered to use OAuth2.0"` o `GoogleSignatureVerifier: package info is not set correctly`, que confirman qué certificado falta.
- Referencia: la ayuda de Play indica que con firma híbrida hay que registrar tres huellas; se vio el mismo caso (Error 10 con clásica + PQC registradas, resuelto al agregar la clave anterior) en el issue `#1525` de `react-native-google-signin` (septiembre 2026).
- **Resolución (27/11/2026):** el usuario consiguió de Play Console las seis huellas que faltaban. Se agregaron por Firebase CLI (`firebase apps:android:sha:create 1:314306530879:android:f164bef23bea00210ef28a <hash>`):
  - SHA-1 de la clave anterior: `71119cb20cbf17f55df66e8986f33e53ad7975f5` (era la que faltaba y explicaba el Error 10 en Android ≤ 16).
  - SHA-256 clásica: `197325471c1db758cc83bf39963d945b350ced5e63c8e65411bd4fcaf0d7f271`.
  - SHA-256 PQC: `26bd6ea8b057bdddf65218f798e571cf846e6100b9afafb3c3789993f52cf3b4`.
  - SHA-256 de la clave anterior: `9184c044e769204ed2d95633473261c6ac64996e7e539fcd293c9c51dd1c9d17`.
  - Verificado con `apps:android:sha:list`: quedaron **10 huellas** (5 SHA-1: depuración, clásica, PQC, anterior y carga; y 5 SHA-256: depuración, carga, clásica, PQC y anterior).
  - Se descargó un nuevo `google-services.json`, que ahora incluye 5 entradas `client_type: 1`. El client ID web sigue siendo `…ikn8nrfq21…`, sin cambios.
  - Recompilado con `bundleRelease assembleRelease` → `BUILD SUCCESSFUL`. Como el `default_web_client_id` no cambió, el AAB/APK quedaron `UP-TO-DATE` (idénticos a la v7 ya generada).
  - **Confirmado el 27/11/2026:** el usuario probó el login desde la app instalada por Play y el Error 10 desapareció.

### 30. Versión 8 (1.7) definitiva con las correcciones (27/11/2026)

- A pedido del usuario se generó una **nueva versión** que ya incluye el `google-services.json` con las 10 huellas (sección 29) y el texto de la versión actualizado. En `app\build.gradle.kts`: `versionCode = 8`, `versionName = "1.7"`. El cuadro "Acerca de" (`HomeScreen.kt`) muestra **Versión 1.7**.
- Esta versión **sustituye a la v7 (1.6)** preparada antes de descubrir la clave de firma anterior; conviene subir esa v7 solo si todavía no se publicó. A su vez, la v8 fue **rechazada** en Play Console y reemplazada por la v9 (sección 31), manteniendo el nombre 1.7.
- Compilación: `.\gradlew.bat bundleRelease assembleRelease testDebugUnitTest` → `BUILD SUCCESSFUL` (84 tareas, 34 ejecutadas). Solo advertencias de deprecación ya conocidas.
- Pruebas: **9/9** unitarias sin fallos. Las 4 pruebas Compose siguen sin ejecutarse por falta de dispositivo.
- Artefactos regenerados listos para Play Console:
  - `app\build\outputs\bundle\release\app-release.aab` (6,08 MB).
  - `app\build\outputs\apk\release\app-release.apk`: verificado con `aapt` como `versionCode='8'`, `versionName='1.7'`, paquete `com.marlo.micuentas`, `targetSdk=36`.
  - `app\build\outputs\mapping\release\mapping.txt` (44 MB).
  - `app\build\outputs\native-debug-symbols\release\native-debug-symbols.zip` (19 KB), con las cuatro ABI y `.so` idénticos a los del AAB.
- Firma verificada con `apksigner`: SHA-1 `ccdd43002d4b774714bf6600556b252be10ee654` / SHA-256 `4ba82fada263ac2cb28cab8853edd8977d7875cf4bd742733b8320102cc0d6e3` (misma keystore).
- Texto sugerido para **"¿Qué hay de nuevo?"**: *"Versión 1.7: corrige el inicio de sesión con Google en la app descargada de Play mediante el registro de todos los certificados de firma."*
- Sigue pendiente la comprobación en el teléfono del usuario con la app instalada desde Play (no hay dispositivos conectados aquí).

### 31. Versión 9 (1.7) — reemplazo de la v8 rechazada (27/11/2026)

- Play Console **rechazó la versión 8**, así que el usuario pidió mantener el nombre visible **1.7** y subir solo el **versionCode a 9**. En `app\build.gradle.kts`: `versionCode = 9`, `versionName = "1.7"` (sin cambios en el texto del cuadro "Acerca de", que sigue mostrando Versión 1.7).
- Compilación: `.\gradlew.bat bundleRelease assembleRelease testDebugUnitTest` → `BUILD SUCCESSFUL` (84 tareas, 23 ejecutadas). Pruebas unitarias en caché, 9/9 sin fallos.
- Artefactos regenerados (son los que se deben subir):
  - `app\build\outputs\bundle\release\app-release.aab` (6,08 MB).
  - `app\build\outputs\apk\release\app-release.apk` — `aapt` confirma `versionCode='9'`, `versionName='1.7'`, paquete `com.marlo.micuentas`, `targetSdk=36`.
  - `app\build\outputs\mapping\release\mapping.txt` (44 MB).
  - `app\build\outputs\native-debug-symbols\release\native-debug-symbols.zip` (19 KB), regenerado con las cuatro ABI.
- Firma verificada con `apksigner`: SHA-1 `ccdd43002d4b774714bf6600556b252be10ee654` (misma keystore de siempre).
- Se mantiene el texto de novedades de la sección 30 (*"Versión 1.7: corrige el inicio de sesión con Google…"*), porque el nombre de versión no cambió.
- Razón probable del rechazo de la v8: el código 8 ya estaba ocupado por otra release en Play Console; por eso se sube uno más alto sin cambiar el nombre visible.

### 32. Segundo error de login: `Permission denied on the service` (27/11/2026)

- Con el Error 10 resuelto, el usuario reportó un error distinto en `LoginScreen.kt:90` (failure de `FirebaseAuth.signInWithCredential`): **"An internal error has occurred. [ Permission denied on the service. ]"**. El token de Google ya se obtenía bien; el rechazo venía del backend de Firebase Auth.
- **Causa encontrada:** la clave de API de Android de Firebase (`AIzaSyD6Hzry…`, UID `7070de32-…`, "Android key (auto created by Firebase)") tenía la restricción *Android Apps* con **solo dos huellas** (debug `d942…` y carga `ccdd…`). Faltaban las tres huellas de Play (`16b1…`, `f8e8…`, `7111…`), que son las que presenta la app instalada desde Play Console. La bitácora ya lo advertía en la sección 19, pero no se había actualizado cuando se agregaron las huellas en Firebase (sección 29).
- **Corrección aplicada por gcloud CLI:**
  `gcloud services api-keys update projects/314306530879/locations/global/keys/7070de32-31b9-4566-8157-16e73b7c7ad5 --append --allowed-application=sha1_fingerprint=<huella>,package_name=com.marlo.micuentas …`
  Las 5 SHA-1 quedaron en la clave y se conservaron las restricciones de API (incluidas `identitytoolkit.googleapis.com` y `securetoken.googleapis.com`).
- **Verificación:** se enviaron peticiones de prueba a `identitytoolkit.googleapis.com/v1/accounts:signInWithIdp` con la clave y los encabezados `X-Android-Package`/`X-Android-Cert` de cada una de las 5 huellas. Todas devuelven `400 INVALID_IDP_RESPONSE` (token falso, o sea que la clave **sí pasa** la restricción). Con una huella inventada devuelve `403 API_KEY_ANDROID_APP_BLOCKED`. Sin encabezados Android devuelve exactamente `403 Permission denied on the service.`, que reproduce el mensaje del usuario.
- **Descartado también:** App Check no está aplicado (los servicios `identitytoolkit` y `firestore` no tienen `enforcementState`), el proveedor Google sigue habilitado y su client ID es el mismo del `google-services.json`, la clave compilada es la correcta y el AAB v9 ya contiene todas las huellas. No hace falta recompilar ni subir otra versión por este cambio: es una corrección del lado de Google Cloud.
- **Confirmado el 27/11/2026:** el usuario repitió el login con la app instalada desde Play y **entró correctamente**, sin el Error 10 ni el `Permission denied on the service`. No hizo falta aplicar el workaround de quitar la restricción "Android Apps".
- **Resultado:** acceso con Google funcionando en la versión publicada en Play. Se cierra la incidencia de login.

### 33. Cierre del día (27/11/2026)

- El usuario confirmó que **todo quedó funcionando perfecto** con la app instalada desde Google Play: login con Google, sin Error 10 ni error de permisos.
- Corrección definitiva = combinación de (1) las 10 huellas en Firebase (sección 29), (2) las 5 SHA-1 en la clave de API de Android (sección 32) y (3) la versión 9 / 1.7 ya compilada y subida (sección 31). No se requirieron más versiones ni cambios de código para el login.
- Se da por cerrada la jornada. Quedan únicamente las tareas administrativas de Play Console que ya estaban listadas (ficha, precio, política/URL de eliminación, cuenta de prueba y test cerrado si aplica), además de las pruebas Compose pendientes de dispositivo.

---

## Decisiones importantes (acordadas con el usuario)

- El interés y las cuotas se aplican a nivel de **deuda o préstamo**, no por monto: el usuario da ejemplo "2 carteras de ₡20.000 = ₡40.000, y a ese total le agrego el interés y las cuotas".
- La tarjeta de perfil solo **muestra** datos; todas las acciones (editar perfil, cambiar foto, ajustes) viven en el menú de tres líneas.
- Los recordatorios se guardan en `ajustes` y el switch apaga el envío real de notificaciones.
- El saludo se muestra **cada vez** que se abre la app (decisión del usuario).
- El acceso con Google es obligatorio en Android; no se permite usar la app sin cuenta (decisión del usuario del 24/11/2026). La web fue eliminada el 27/11/2026.

---

## Archivos principales (por si se quiere retocar algo)

- `app\src\main\java\com\marlo\micuentas\ui\screen\HomeScreen.kt` — pantalla de inicio: perfil, 4 tarjetas (deudas, préstamos, historial de deudas e historial de ganancias) y menú lateral 70%.
- `app\src\main\java\com\marlo\micuentas\ui\screen\SplashScreen.kt` — pantalla de saludo animada.
- `app\src\main\java\com\marlo\micuentas\ui\screen\LoginScreen.kt` — pantalla de acceso con Google.
- `app\src\main\java\com\marlo\micuentas\ui\screen\HistorialScreen.kt` — lista de deudas pagadas.
- `app\src\main\java\com\marlo\micuentas\ui\screen\DebtListScreen.kt` — lista "Mis deudas" con resumen.
- `app\src\main\java\com\marlo\micuentas\ui\screen\AddDebtScreen.kt` — crear/editar deuda (montos + interés + cuotas).
- `app\src\main\java\com\marlo\micuentas\ui\screen\DebtDetailScreen.kt` — detalle de deuda y abonos.
- `app\src\main\java\com\marlo\micuentas\ui\screen\AddPaymentScreen.kt` — registrar un abono.
- `app\src\main\java\com\marlo\micuentas\ui\navigation\AppNavigation.kt` — rutas de la app (saludo → home → lista → detalle, etc.).
- `app\src\main\java\com\marlo\micuentas\data\Debt.kt` — modelo de la deuda (interés, cuotas, fecha de finalización).
- `app\src\main\java\com\marlo\micuentas\data\AppDatabase.kt` — base de datos local y migraciones (versión actual: 6).
- `app\src\main\java\com\marlo\micuentas\data\Repository.kt` — lógica de guardar/borrar y de marcar/reabrir deudas y préstamos pagados.
- `app\src\main\java\com\marlo\micuentas\data\CloudSyncManager.kt` — sincronización con Google/Firestore.
- `app\src\main\java\com\marlo\micuentas\ui\screen\AddLoanScreen.kt`, `LoanListScreen.kt`, `LoanDetailScreen.kt`, `AddLoanPaymentScreen.kt`, `HistorialPrestamosScreen.kt` — préstamos y ganancias.
- `app\src\main\java\com\marlo\micuentas\util\Formatos.kt` — formato de moneda (₡), fechas y horas.
- `app\src\main\java\com\marlo\micuentas\ui\theme\Color.kt` — colores de la app (verdes, ámbar, rojo).
- `app\src\test\java\com\marlo\micuentas\util\FormatosTest.kt` — pruebas de formato de moneda y fechas.
- `app\src\main\AndroidManifest.xml` — permisos, backup desactivado y bloqueo de tráfico sin cifrar.
- `app\build.gradle.kts` — firma de lanzamiento, versión 1.7 (código 9), targetSdk 36 y dependencias de pruebas de interfaz.
- `gradle\libs.versions.toml` — versiones de AGP (8.9.2), Kotlin y librerías.
- `firestore.rules` y `firestore.indexes.json` — reglas e índices de Firestore (en la raíz, los usa Android).
- `firebase.json` y `.firebaserc` — configuración de Firebase (solo Firestore y Google Sign-In).
- `app\src\debug\java\com\marlo\micuentas\AppCheckInitializer.kt` y `app\src\release\java\com\marlo\micuentas\AppCheckInitializer.kt` — proveedor de App Check según la variante.
- `app\src\test\java\com\marlo\micuentas\ui\navigation\RutasTest.kt` — pruebas de las rutas.
- `app\src\androidTest\java\com\marlo\micuentas\ui\PantallaSaludoTest.kt` — pruebas Compose del saludo.
- `signing\` (no versionado) — keystore de lanzamiento, contraseña y huella SHA-1.

---

## Estado actual y próximos pasos

- **Funciona:** saludo animado → acceso obligatorio con Google → Home con perfil → deudas y préstamos (crear/editar, interés, cuotas, abonos/cobros) → historiales con fecha y hora → recordatorios con switch → sincronización con Firestore. **Solo Android**; la web fue eliminada.
- **Verificado el 27/11/2026:** Android compila con AGP 8.9.2 y `targetSdk = 36`, pasa 9 pruebas unitarias (`.\gradlew.bat testDebugUnitTest`) y las 4 pruebas Compose compilan (`assembleDebugAndroidTest`). AAB y APK release firmados regenerados con `bundleRelease assembleRelease` (`signReleaseBundle` correcto), ya con el enlace de política incluido. Ver secciones 21, 28 y 30.
- **Firebase (27/11/2026):** Hosting de la app desactivado y app web / clave de navegador / reCAPTCHA web eliminados; queda activo solo el sitio `micuentas-privacidad` para la política; dominio de Auth solo `micuentas-cr-2026.firebaseapp.com`; reglas desplegadas desde la raíz; App Check de Android en modo observación. Ver secciones 19, 20 y 21.
- **Firma (27/11/2026):** app v9 (1.7) con keystore propia y R8 activado; AAB listo en `app\build\outputs\bundle\release\app-release.aab`, `mapping.txt` en `app\build\outputs\mapping\release\mapping.txt` y símbolos en `app\build\outputs\native-debug-symbols\release\native-debug-symbols.zip`. Ver secciones 16, 22, 23, 24, 25, 28, 30 y 31.
- **Firebase / Google Sign-In (27/11/2026):** las 10 huellas (5 SHA-1 + 5 SHA-256) están dadas de alta, `app\google-services.json` se descargó de nuevo y la clave de API de Android tiene las 5 SHA-1. **Login verificado por el usuario en la app instalada desde Play.** Ver secciones 27, 29, 30, 32 y 33.
- **Pendiente en Play Console (solo administrativo):** completar/verificar la ficha, precio (app de pago), Play App Signing, política de privacidad **y URL de eliminación de cuenta**, cuenta de prueba para el revisor y, si aplica, test cerrado de 12 testers / 14 días. Las huellas en Firebase y la clave de API ya están completas (secciones 29 y 32). Ver secciones 19, 22, 28, 29, 30, 31, 32 y 33.
- **Pendiente local (opcional):** conectar un dispositivo y ejecutar `.\gradlew.bat connectedAndroidTest` para correr las 4 pruebas Compose. Ver sección 17.
- **Error 10 (27/11/2026) — RESUELTO:** faltaba la tercera clave de firma de Play ("Previous app signing key", usada en Android ≤ 16). Se registraron sus huellas y las SHA-256 restantes; quedaron 10 huellas en Firebase. Confirmado por el usuario (sección 29).
- **`Permission denied on the service` (27/11/2026) — RESUELTO:** era la restricción *Android Apps* de la clave de API, que solo tenía 2 huellas. Se agregaron las 3 de Play, quedaron las 5, y el usuario confirmó que entró sin errores. No requirió nueva versión (sección 32).
- **Cierre (27/11/2026):** incidencia de login cerrada; el usuario confirmó que todo quedó perfecto. Ver sección 33.
