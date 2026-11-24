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
- Ya está configurada para **Firebase Hosting** del proyecto `micuentas-cr-2026` (`web/firebase.json` y `web/.firebaserc`); falta ejecutar `firebase deploy` desde `web` cuando se quiera publicar.
- Reglas de seguridad en `web/firestore.rules`: cada usuario solo puede leer y escribir su propio `users/{uid}` y sus subcolecciones.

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

---

## Estado actual y próximos pasos

- **Funciona:** saludo animado → acceso obligatorio con Google → Home con perfil → deudas y préstamos (crear/editar, interés, cuotas, abonos/cobros) → historiales con fecha y hora → recordatorios con switch → sincronización con Firestore → app web con los mismos datos.
- **Verificado el 24/11/2026:** Android compila con `.\gradlew.bat assembleDebug` y la web compila con `npm run build` (en `web`).
- **Pendiente:**
  - Ejecutar `firebase deploy` desde `web` para publicar la versión web en Firebase Hosting.
  - Confirmar en la consola de Firebase que las reglas de `web/firestore.rules` estén desplegadas.
  - Subir `versionCode` y `versionName` antes de una actualización formal.
  - Agregar pruebas automatizadas (actualmente no hay).
