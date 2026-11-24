# Bitácora — Mi Cuentas

Registro de todo lo que se ha ido haciendo en la app, en orden cronológico. Está escrita en lenguaje simple para que cualquiera (aunque no sepa programar) entienda qué hay hecho y qué falta.

---

## Información general

- **App:** Mi Cuentas (control de deudas y préstamos personales).
- **Tipo:** App Android (Kotlin con Jetpack Compose) y app web instalable/PWA (React con Vite).
- **Moneda:** Colones costarricenses (₡).
- **Idioma de la app:** Español (tuteo).
- **Dispositivos de prueba:** Xiaomi (adb `ffa9a1dd`) y un teléfono nuevo (adb `EAONTC6HIR85VCJB`).
- **Datos guardados:** Base de datos local en el teléfono (Room). Si se inicia sesión con Google, se sincronizan con Firestore (`users/{uid}/debts` y `users/{uid}/loans`) y también se pueden ver desde la app web. Al desinstalar sin haber iniciado sesión se borran los datos locales.

---

## Cómo compilar e instalar (cada vez que se cambia algo)

1. Compilar: `.\gradlew.bat assembleDebug`
2. Ver teléfono conectado: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices`
3. Instalar: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s <ID_TELEFONO> install -r "app\build\outputs\apk\debug\app-debug.apk"`
4. Abrir la app: `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s <ID_TELEFONO> shell am start -n com.marlo.micuentas/.MainActivity`
5. App web: entrar a `web` y ejecutar `npm run build` (genera `web\dist`). Para probarla en el navegador: `npm run dev`.
6. Pruebas: Android `.\gradlew.bat testDebugUnitTest`; web `npm test` (dentro de `web`).
7. Publicar web: dentro de `web`, `firebase deploy --only hosting` (URL: https://micuentas-cr-2026.web.app).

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

---

## Decisiones importantes (acordadas con el usuario)

- El interés y las cuotas se aplican a nivel de **deuda o préstamo**, no por monto: el usuario da ejemplo "2 carteras de ₡20.000 = ₡40.000, y a ese total le agrego el interés y las cuotas".
- La tarjeta de perfil solo **muestra** datos; todas las acciones (editar perfil, cambiar foto, ajustes) viven en el menú de tres líneas.
- Los recordatorios se guardan en `ajustes` y el switch apaga el envío real de notificaciones.
- El saludo se muestra **cada vez** que se abre la app (decisión del usuario).
- El acceso con Google es obligatorio en Android y en la web; no se permite usar la app sin cuenta (decisión del usuario del 24/11/2026).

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
- `web\src\App.tsx` — rutas de la app web.
- `web\src\services\firestoreService.ts` — lectura y escritura en Firestore.
- `web\src\context\AuthContext.tsx` — inicio de sesión con Google en la web.
- `app\src\test\java\com\marlo\micuentas\util\FormatosTest.kt` — pruebas de formato de moneda y fechas.
- `web\src\utils\formatos.test.ts` y `web\src\types.test.ts` — pruebas de formatos y cálculo de deudas/préstamos.
- `web\vite.config.ts` — división del bundle en módulos más pequeños.
- `web\firebase.json` — reglas de Firestore, Hosting y cabeceras de seguridad.
- `app\src\main\AndroidManifest.xml` — permisos, backup desactivado y bloqueo de tráfico sin cifrar.

---

## Estado actual y próximos pasos

- **Funciona:** saludo animado → acceso obligatorio con Google → Home con perfil → deudas y préstamos (crear/editar, interés, cuotas, abonos/cobros) → historiales con fecha y hora → recordatorios con switch → sincronización con Firestore → app web con los mismos datos.
- **Verificado el 24/11/2026:** Android compila y pasa 6 pruebas con `.\gradlew.bat testDebugUnitTest assembleDebug`; la web compila y pasa 12 pruebas con `npm run build` y `npm test` (en `web`). `npm audit` da 0 vulnerabilidades.
- **Publicado:** web en https://micuentas-cr-2026.web.app y reglas de Firestore activas y coincidentes con el código.
- **Revisión de seguridad (24/11/2026):** Android sin backup ni tráfico claro; reglas de Firestore con acceso por usuario y URL de foto solo HTTPS; cabeceras de seguridad activas en la web; `npm audit` en 0. Ver detalles en la sección 14.
- **Pendiente / ideas futuras:**
  - Revisar en la consola de Firebase las restricciones de claves de API, los dominios autorizados y activar App Check (sección 14).
  - Firmar la app con una keystore propia para publicar en Google Play (hoy solo se genera el APK debug).
  - Agregar pruebas de interfaz (Compose / React) si se quiere cubrir la navegación completa.
