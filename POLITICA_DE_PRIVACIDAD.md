# Política de privacidad — Mi Cuentas

**Última actualización:** 27 de noviembre de 2026.

Mi Cuentas es una aplicación para Android (paquete `com.marlo.micuentas`) que sirve para registrar y controlar deudas y préstamos personales en colones costarricenses (₡). Esta política explica qué datos maneja la app, para qué los usa y qué opciones tenés.

## 1. Responsable del tratamiento

El responsable de los datos es **Marlon Blanco**. Para consultas, correcciones o solicitudes de eliminación podés escribir a **marlonblanco80@gmail.com**.

## 2. Datos que recopilamos

**a) Cuenta de Google.** Para entrar se usa el inicio de sesión con Google (Firebase Authentication). Recibimos el nombre, el correo electrónico, la foto de perfil y el identificador único (UID) de tu cuenta de Google. La app no conoce ni almacena tu contraseña.

**b) Datos del perfil.** Si los completás, la app guarda nombre, correo electrónico, teléfono, ciudad, fecha de nacimiento, URL de la foto y la preferencia de recordatorios activados/desactivados.

**c) Datos financieros que ingresás.** Deudas y préstamos con su nombre, montos, descripción de cada monto, fecha límite, tipo de interés (porcentaje o monto fijo), tasa, cantidad de cuotas, abonos o cobros con su nota, y fechas de creación y finalización.

**d) Datos técnicos y de seguridad.** Identificadores necesarios para Firebase y señales de integridad del dispositivo y de la app (App Check / Play Integrity). No recopilamos publicidad, ubicación, contactos ni estadísticas de uso.

## 3. Para qué usamos los datos

- Identificar tu cuenta y mantener tus datos privados por usuario.
- Guardar y sincronizar tus deudas, préstamos y perfil entre tus sesiones.
- Enviar recordatorios locales de fechas límites, solo si activaste esa opción.
- Verificar que la app sea legítima y proteger el acceso a tus datos.

No usamos tus datos para publicidad, perfiles comerciales ni los vendemos a terceros.

## 4. Permisos que solicita la app

- **INTERNET:** necesario para sincronizar con Firebase.
- **POST_NOTIFICATIONS:** necesario para mostrar los recordatorios.

La app no pide permiso de ubicación, contactos, cámara, micrófono ni almacenamiento externo.

## 5. Dónde se guardan los datos

- **En el teléfono:** en una base de datos local (Room) dentro del almacenamiento privado de la app. Las copias de seguridad del sistema están desactivadas (`allowBackup = false`).
- **En la nube:** en Cloud Firestore del proyecto `micuentas-cr-2026`, en los documentos `users/{uid}`, `users/{uid}/debts` y `users/{uid}/loans`. Las reglas de seguridad permiten que **solo el usuario autenticado** lea y escriba sus propios documentos.
- La sincronización a la nube ocurre cuando iniciás sesión con Google. Si usás la app sin sesión, los datos quedan solo en el teléfono.

La información se transmite cifrada mediante HTTPS/TLS. Google puede alojar los datos en centros de datos ubicados fuera de Costa Rica.

## 6. Con quién compartimos los datos

Solo con **Google LLC** y sus servicios Firebase (Authentication, Cloud Firestore y App Check / Play Integrity) y con Google Play, que son necesarios para que la app funcione. No compartimos datos con anunciantes, corredores de datos ni otros terceros. La app no incluye anuncios, analytics de terceros ni rastreadores.

## 7. Conservación y eliminación

Tus datos se conservan mientras uses la app. Al desinstalarla se borran los datos locales, pero **no se borran automáticamente los datos de Firestore**. Podés eliminar tu cuenta y toda tu información de dos formas:

- **Dentro de la app:** menú de tres líneas → **Eliminar mi cuenta**. Después de confirmar tu identidad con Google, se borran de inmediato la cuenta de Firebase Auth y los documentos `users/{uid}`, `users/{uid}/debts` y `users/{uid}/loans`, además de los datos guardados en el teléfono.
- **Desde la web (sin la app):** en https://micuentas-privacidad.web.app/eliminar-cuenta.html o escribiendo a **marlonblanco80@gmail.com** con el correo de tu cuenta de Google. Eliminamos los datos en un plazo máximo de **30 días hábiles** y confirmamos por correo.

No conservamos los datos de la cuenta una vez eliminada. Solo guardamos el intercambio de correos de la solicitud para responderte y atender obligaciones legales eventuales. También podés pedir en cualquier momento una copia de tus datos o la corrección de los mismos escribiendo a esa dirección.

## 8. Tus derechos

Podés solicitar acceso, rectificación, eliminación, portabilidad o limitación del tratamiento de tus datos personales. Para hacerlo, usá la dirección de correo indicada arriba. Guardaremos un registro mínimo de la solicitud para poder responderte.

## 9. Cambios en esta política

Si cambia algo en la app que afecte tus datos, actualizaremos este documento y la fecha de "Última actualización". La versión publicada en la URL de la política es la vigente.

---

**Contacto:** marlonblanco80@gmail.com
