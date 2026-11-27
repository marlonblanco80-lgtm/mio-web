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
- **Pendiente en Play Console (manual):** crear la app con el paquete `com.marlo.micuentas`, subir `app-release.aab`, poner precio, aceptar Play App Signing, agregar en Firebase la huella que indique Play (y la propia `CCDD...`) para Google Sign-In, completar ficha/íconos/descripción/clasificación/Seguridad de datos/política de privacidad. Si la cuenta es personal creada después del 13/11/2023: test cerrado con al menos 12 testers durante 14 días antes de pedir producción. Como el acceso con Google es obligatorio, entregar una cuenta de prueba al revisor.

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
- `app\build.gradle.kts` — firma de lanzamiento, versión 1.2, targetSdk 36 y dependencias de pruebas de interfaz.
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
- **Verificado el 27/11/2026:** Android compila con AGP 8.9.2 y `targetSdk = 36`, pasa 9 pruebas unitarias (`.\gradlew.bat testDebugUnitTest`) y las 4 pruebas Compose compilan (`assembleDebugAndroidTest`). AAB y APK release firmados regenerados con `bundleRelease assembleRelease` (`signReleaseBundle` correcto), ya con el enlace de política incluido. Ver sección 21.
- **Firebase (27/11/2026):** Hosting de la app desactivado y app web / clave de navegador / reCAPTCHA web eliminados; queda activo solo el sitio `micuentas-privacidad` para la política; dominio de Auth solo `micuentas-cr-2026.firebaseapp.com`; reglas desplegadas desde la raíz; App Check de Android en modo observación. Ver secciones 19, 20 y 21.
- **Firma (27/11/2026):** app v3 (1.2) con keystore propia; AAB listo en `app\build\outputs\bundle\release\app-release.aab`. Ver sección 16.
- **Pendiente en Play Console:** crear la app, subir el AAB, configurar **precio (app de pago)**, Play App Signing, huellas SHA-1 en Firebase, ficha y política de privacidad, cuenta de prueba para el revisor y, si aplica, test cerrado de 12 testers / 14 días. Ver sección 19.
- **Pendiente local:** conectar un dispositivo y ejecutar `.\gradlew.bat connectedAndroidTest` para correr las 4 pruebas Compose. Ver sección 17.
