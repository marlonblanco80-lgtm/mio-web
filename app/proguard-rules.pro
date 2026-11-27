# Reglas de R8 para el build de lanzamiento.
#
# Las librerías del proyecto (Firebase Auth/Firestore/App Check, Jetpack Compose,
# Room, WorkManager, Navigation y Google Sign-In) incluyen sus propias reglas
# consumer, así que no hace falta agregarlas aquí.
#
# La app no serializa modelos propios por reflexión: Firestore se lee campo por
# campo en CloudSyncManager y Room genera su código de acceso en tiempo de
# compilación. Por eso no se necesitan reglas -keep adicionales.
#
# El archivo de desofuscación generado está en:
#   app/build/outputs/mapping/release/mapping.txt
# Debe subirse a Play Console junto con el App Bundle de esta versión.
