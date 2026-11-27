package com.marlo.micuentas.data

import android.content.Context
import androidx.room.withTransaction
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CloudUserState(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = ""
)

data class CloudProfile(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val ciudad: String = "",
    val fechaNacimiento: Long? = null,
    val fotoUrl: String = "",
    val notificaciones: Boolean = true
)

class CloudSyncManager(
    private val context: Context,
    private val db: AppDatabase
) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val syncPrefs = context.getSharedPreferences("cloud_sync_map", Context.MODE_PRIVATE)
    private val perfilPrefs = context.getSharedPreferences("perfil", Context.MODE_PRIVATE)
    private val ajustesPrefs = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow<CloudUserState?>(null)
    val currentUser: StateFlow<CloudUserState?> = _currentUser

    private val _profileFlow = MutableStateFlow<CloudProfile?>(null)
    val profileFlow: StateFlow<CloudProfile?> = _profileFlow

    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing

    private var profileListener: ListenerRegistration? = null
    private var debtsListener: ListenerRegistration? = null
    private var loansListener: ListenerRegistration? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (_currentUser.value?.uid != user?.uid) {
            if (user != null) {
                onSignedIn(user)
            } else {
                stopListeners()
                _profileFlow.value = null
                _currentUser.value = null
            }
        }
    }

    init {
        auth.currentUser?.let { user ->
            _currentUser.value = user.toCloudUser()
            startSync(user)
        }
        auth.addAuthStateListener(authStateListener)
    }

    private fun FirebaseUser.toCloudUser(): CloudUserState = CloudUserState(
        uid = uid,
        email = email.orEmpty(),
        displayName = displayName.orEmpty(),
        photoUrl = photoUrl?.toString().orEmpty()
    )

    fun onSignedIn(user: FirebaseUser) {
        _currentUser.value = user.toCloudUser()
        startSync(user)
    }

    fun signOut() {
        stopListeners()
        _currentUser.value = null
        _profileFlow.value = null
        auth.signOut()
        scope.launch {
            syncPrefs.edit().clear().apply()
            db.clearAllTables()
        }
    }

    /**
     * Elimina la cuenta de forma permanente: primero los datos en Firestore (mientras
     * todavía hay sesión), luego la cuenta de Firebase Auth y por último los datos locales.
     * Si Firebase pide una autenticación reciente, se usa la credencial de Google
     * obtenida justo antes desde la pantalla de la app.
     */
    suspend fun eliminarCuenta(credential: AuthCredential? = null) {
        val user = auth.currentUser ?: return
        val uid = user.uid
        if (credential != null) {
            user.reauthenticate(credential).await()
        }

        eliminarSubcoleccion(uid, "debts")
        eliminarSubcoleccion(uid, "loans")
        firestore.collection("users").document(uid).delete().await()
        user.delete().await()

        stopListeners()
        _currentUser.value = null
        _profileFlow.value = null
        auth.signOut()

        syncPrefs.edit().clear().apply()
        perfilPrefs.edit().clear().apply()
        ajustesPrefs.edit().clear().apply()
        File(context.filesDir, "perfil_foto.jpg").delete()
        db.clearAllTables()
    }

    private suspend fun eliminarSubcoleccion(uid: String, nombre: String) {
        val documentos = firestore.collection("users").document(uid).collection(nombre).get().await()
        for (documento in documentos) {
            documento.reference.delete().await()
        }
    }

    private fun stopListeners() {
        profileListener?.remove()
        debtsListener?.remove()
        loansListener?.remove()
        profileListener = null
        debtsListener = null
        loansListener = null
    }

    private fun startSync(user: FirebaseUser) {
        stopListeners()
        val lastUid = syncPrefs.getString("last_uid", null)
        if (lastUid != null && lastUid != user.uid) {
            syncPrefs.edit().clear().apply()
            scope.launch {
                db.clearAllTables()
                iniciarSincronizacionInterna(user)
            }
        } else {
            syncPrefs.edit().putString("last_uid", user.uid).apply()
            scope.launch {
                iniciarSincronizacionInterna(user)
            }
        }
    }

    private suspend fun iniciarSincronizacionInterna(user: FirebaseUser) {
        _syncing.value = true
        try {
            subirPendientesLocales(user.uid)
            inicializarPerfilEnNubeSiNoExiste(user)
            escucharPerfil(user.uid)
            escucharDeudas(user.uid)
            escucharPrestamos(user.uid)
        } finally {
            _syncing.value = false
        }
    }

    private suspend fun inicializarPerfilEnNubeSiNoExiste(user: FirebaseUser) {
        val docRef = firestore.collection("users").document(user.uid)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            val nombreLocal = perfilPrefs.getString("nombre", "").orEmpty().ifBlank { user.displayName.orEmpty() }
            val emailLocal = perfilPrefs.getString("email", "").orEmpty().ifBlank { user.email.orEmpty() }
            val telLocal = perfilPrefs.getString("telefono", "").orEmpty()
            val ciudadLocal = perfilPrefs.getString("ciudad", "").orEmpty()
            val fechaNac = perfilPrefs.getLong("fechaNacimiento", 0L).takeIf { it > 0 }
            val notif = ajustesPrefs.getBoolean("notificaciones", true)

            val data = hashMapOf<String, Any?>(
                "nombre" to nombreLocal.take(120),
                "email" to emailLocal.take(200),
                "telefono" to telLocal.take(40),
                "ciudad" to ciudadLocal.take(100),
                "fechaNacimiento" to fechaNac,
                "fotoUrl" to (user.photoUrl?.toString() ?: "").take(2000),
                "notificaciones" to notif
            )
            docRef.set(data).await()
        }
    }

    private fun escucharPerfil(uid: String) {
        profileListener = firestore.collection("users").document(uid)
            .addSnapshotListener { snap, _ ->
                if (snap == null || !snap.exists()) return@addSnapshotListener
                val p = CloudProfile(
                    nombre = snap.getString("nombre").orEmpty(),
                    email = snap.getString("email").orEmpty(),
                    telefono = snap.getString("telefono").orEmpty(),
                    ciudad = snap.getString("ciudad").orEmpty(),
                    fechaNacimiento = snap.getLong("fechaNacimiento"),
                    fotoUrl = snap.getString("fotoUrl").orEmpty(),
                    notificaciones = snap.getBoolean("notificaciones") ?: true
                )
                perfilPrefs.edit()
                    .putString("nombre", p.nombre)
                    .putString("email", p.email)
                    .putString("telefono", p.telefono)
                    .putString("ciudad", p.ciudad)
                    .putLong("fechaNacimiento", p.fechaNacimiento ?: 0L)
                    .apply()
                ajustesPrefs.edit().putBoolean("notificaciones", p.notificaciones).apply()
                _profileFlow.value = p
            }
    }

    fun pushProfile(
        nombre: String,
        email: String,
        telefono: String,
        ciudad: String,
        fechaNacimiento: Long?,
        notificaciones: Boolean
    ) {
        val user = auth.currentUser ?: return
        val data = hashMapOf<String, Any?>(
            "nombre" to nombre.take(120),
            "email" to email.take(200),
            "telefono" to telefono.take(40),
            "ciudad" to ciudad.take(100),
            "fechaNacimiento" to fechaNacimiento,
            "fotoUrl" to (user.photoUrl?.toString() ?: "").take(2000),
            "notificaciones" to notificaciones
        )
        firestore.collection("users").document(user.uid)
            .set(data, SetOptions.merge())
    }

    private suspend fun subirPendientesLocales(uid: String) {
        val debts = db.debtDao().getAll()
        for (d in debts) {
            if (getDebtCloudId(d.id) == null) {
                pushDebtInternal(uid, d.id)
            }
        }
        val loans = db.loanDao().getAll()
        for (l in loans) {
            if (getLoanCloudId(l.id) == null) {
                pushLoanInternal(uid, l.id)
            }
        }
    }

    private fun escucharDeudas(uid: String) {
        debtsListener = firestore.collection("users").document(uid).collection("debts")
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                scope.launch {
                    val remoteIds = snap.documents.map { it.id }.toSet()

                    // Eliminar locales que ya no existen en la nube
                    val allLocal = db.debtDao().getAll()
                    for (localDebt in allLocal) {
                        val cid = getDebtCloudId(localDebt.id)
                        if (cid != null && cid !in remoteIds) {
                            db.debtDao().delete(localDebt)
                            removeDebtMapping(localDebt.id, cid)
                        }
                    }

                    // Upsert deudas desde la nube
                    for (doc in snap.documents) {
                        val cloudId = doc.id
                        val nombre = doc.getString("nombre")?.takeIf { it.isNotBlank() } ?: continue
                        val fechaLimite = doc.getLong("fechaLimite")
                        val tipoInteres = doc.getString("tipoInteres") ?: TIPO_INTERES_PORCENTAJE
                        val interesPorcentaje = (doc.get("interesPorcentaje") as? Number)?.toDouble() ?: 0.0
                        val interesMonto = (doc.get("interesMonto") as? Number)?.toDouble() ?: 0.0
                        val cantidadCuotas = (doc.get("cantidadCuotas") as? Number)?.toInt()
                        val fechaFinalizacion = doc.getLong("fechaFinalizacion")
                        val fechaCreacion = (doc.get("fechaCreacion") as? Number)?.toLong() ?: System.currentTimeMillis()

                        @Suppress("UNCHECKED_CAST")
                        val montosRaw = doc.get("montos") as? List<Map<String, Any?>> ?: emptyList()

                        @Suppress("UNCHECKED_CAST")
                        val movsRaw = doc.get("movimientos") as? List<Map<String, Any?>> ?: emptyList()

                        db.withTransaction {
                            val existingLocalId = getDebtLocalId(cloudId)
                            val localId = if (existingLocalId != null && db.debtDao().getById(existingLocalId) != null) {
                                val updated = Debt(
                                    id = existingLocalId,
                                    nombre = nombre,
                                    fechaLimite = fechaLimite,
                                    tipoInteres = tipoInteres,
                                    interesPorcentaje = interesPorcentaje,
                                    interesMonto = interesMonto,
                                    cantidadCuotas = cantidadCuotas,
                                    fechaFinalizacion = fechaFinalizacion,
                                    fechaCreacion = fechaCreacion
                                )
                                db.debtDao().update(updated)
                                existingLocalId
                            } else {
                                val insertedId = db.debtDao().insert(
                                    Debt(
                                        nombre = nombre,
                                        fechaLimite = fechaLimite,
                                        tipoInteres = tipoInteres,
                                        interesPorcentaje = interesPorcentaje,
                                        interesMonto = interesMonto,
                                        cantidadCuotas = cantidadCuotas,
                                        fechaFinalizacion = fechaFinalizacion,
                                        fechaCreacion = fechaCreacion
                                    )
                                )
                                saveDebtMapping(insertedId, cloudId)
                                insertedId
                            }

                            db.montoDao().deleteByDebt(localId)
                            val montos = montosRaw.mapNotNull { m ->
                                val base = (m["montoBase"] as? Number)?.toDouble() ?: return@mapNotNull null
                                MontoDeuda(
                                    debtId = localId,
                                    descripcion = (m["descripcion"] as? String).orEmpty(),
                                    montoBase = base
                                )
                            }
                            if (montos.isNotEmpty()) {
                                db.montoDao().insertAll(montos)
                            }

                            db.paymentDao().deleteByDebt(localId)
                            val payments = movsRaw.mapNotNull { m ->
                                val monto = (m["monto"] as? Number)?.toDouble() ?: return@mapNotNull null
                                val fecha = (m["fecha"] as? Number)?.toLong() ?: System.currentTimeMillis()
                                Payment(
                                    debtId = localId,
                                    monto = monto,
                                    fecha = fecha,
                                    nota = (m["nota"] as? String).orEmpty()
                                )
                            }
                            if (payments.isNotEmpty()) {
                                db.paymentDao().insertAll(payments)
                            }
                        }
                    }
                }
            }
    }

    private fun escucharPrestamos(uid: String) {
        loansListener = firestore.collection("users").document(uid).collection("loans")
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                scope.launch {
                    val remoteIds = snap.documents.map { it.id }.toSet()

                    val allLocal = db.loanDao().getAll()
                    for (localLoan in allLocal) {
                        val cid = getLoanCloudId(localLoan.id)
                        if (cid != null && cid !in remoteIds) {
                            db.loanDao().delete(localLoan)
                            removeLoanMapping(localLoan.id, cid)
                        }
                    }

                    for (doc in snap.documents) {
                        val cloudId = doc.id
                        val nombre = doc.getString("nombre")?.takeIf { it.isNotBlank() } ?: continue
                        val fechaLimite = doc.getLong("fechaLimite")
                        val tipoInteres = doc.getString("tipoInteres") ?: TIPO_INTERES_PORCENTAJE
                        val interesPorcentaje = (doc.get("interesPorcentaje") as? Number)?.toDouble() ?: 0.0
                        val interesMonto = (doc.get("interesMonto") as? Number)?.toDouble() ?: 0.0
                        val cantidadCuotas = (doc.get("cantidadCuotas") as? Number)?.toInt()
                        val fechaFinalizacion = doc.getLong("fechaFinalizacion")
                        val fechaCreacion = (doc.get("fechaCreacion") as? Number)?.toLong() ?: System.currentTimeMillis()

                        @Suppress("UNCHECKED_CAST")
                        val montosRaw = doc.get("montos") as? List<Map<String, Any?>> ?: emptyList()

                        @Suppress("UNCHECKED_CAST")
                        val movsRaw = doc.get("movimientos") as? List<Map<String, Any?>> ?: emptyList()

                        db.withTransaction {
                            val existingLocalId = getLoanLocalId(cloudId)
                            val localId = if (existingLocalId != null && db.loanDao().getById(existingLocalId) != null) {
                                val updated = Loan(
                                    id = existingLocalId,
                                    nombre = nombre,
                                    fechaLimite = fechaLimite,
                                    tipoInteres = tipoInteres,
                                    interesPorcentaje = interesPorcentaje,
                                    interesMonto = interesMonto,
                                    cantidadCuotas = cantidadCuotas,
                                    fechaFinalizacion = fechaFinalizacion,
                                    fechaCreacion = fechaCreacion
                                )
                                db.loanDao().update(updated)
                                existingLocalId
                            } else {
                                val insertedId = db.loanDao().insert(
                                    Loan(
                                        nombre = nombre,
                                        fechaLimite = fechaLimite,
                                        tipoInteres = tipoInteres,
                                        interesPorcentaje = interesPorcentaje,
                                        interesMonto = interesMonto,
                                        cantidadCuotas = cantidadCuotas,
                                        fechaFinalizacion = fechaFinalizacion,
                                        fechaCreacion = fechaCreacion
                                    )
                                )
                                saveLoanMapping(insertedId, cloudId)
                                insertedId
                            }

                            db.loanAmountDao().deleteByLoan(localId)
                            val montos = montosRaw.mapNotNull { m ->
                                val base = (m["montoBase"] as? Number)?.toDouble() ?: return@mapNotNull null
                                LoanAmount(
                                    loanId = localId,
                                    descripcion = (m["descripcion"] as? String).orEmpty(),
                                    montoBase = base
                                )
                            }
                            if (montos.isNotEmpty()) {
                                db.loanAmountDao().insertAll(montos)
                            }

                            db.loanPaymentDao().deleteByLoan(localId)
                            val payments = movsRaw.mapNotNull { m ->
                                val monto = (m["monto"] as? Number)?.toDouble() ?: return@mapNotNull null
                                val fecha = (m["fecha"] as? Number)?.toLong() ?: System.currentTimeMillis()
                                LoanPayment(
                                    loanId = localId,
                                    monto = monto,
                                    fecha = fecha,
                                    nota = (m["nota"] as? String).orEmpty()
                                )
                            }
                            if (payments.isNotEmpty()) {
                                db.loanPaymentDao().insertAll(payments)
                            }
                        }
                    }
                }
            }
    }

    fun pushDebt(debtId: Long) {
        val uid = auth.currentUser?.uid ?: return
        scope.launch { pushDebtInternal(uid, debtId) }
    }

    private suspend fun pushDebtInternal(uid: String, debtId: Long) {
        val debt = db.debtDao().getById(debtId) ?: return
        val montos = db.montoDao().getByDebt(debtId)
        if (montos.isEmpty()) return
        val payments = db.paymentDao().getByDebt(debtId)

        val colRef = firestore.collection("users").document(uid).collection("debts")
        val existingCloudId = getDebtCloudId(debtId)
        val docRef = if (existingCloudId != null) colRef.document(existingCloudId) else colRef.document()
        if (existingCloudId == null) {
            saveDebtMapping(debtId, docRef.id)
        }

        val data = hashMapOf<String, Any?>(
            "nombre" to debt.nombre.take(150),
            "fechaLimite" to debt.fechaLimite,
            "tipoInteres" to debt.tipoInteres,
            "interesPorcentaje" to debt.interesPorcentaje,
            "interesMonto" to debt.interesMonto,
            "cantidadCuotas" to debt.cantidadCuotas,
            "fechaFinalizacion" to debt.fechaFinalizacion,
            "fechaCreacion" to debt.fechaCreacion,
            "montos" to montos.map { m ->
                hashMapOf(
                    "id" to m.id.toString(),
                    "descripcion" to m.descripcion.take(150),
                    "montoBase" to m.montoBase
                )
            },
            "movimientos" to payments.map { p ->
                hashMapOf(
                    "id" to p.id.toString(),
                    "monto" to p.monto,
                    "fecha" to p.fecha,
                    "nota" to p.nota.take(300)
                )
            }
        )
        docRef.set(data).await()
    }

    fun deleteDebt(debtId: Long) {
        val uid = auth.currentUser?.uid ?: return
        val cloudId = getDebtCloudId(debtId) ?: return
        removeDebtMapping(debtId, cloudId)
        firestore.collection("users").document(uid).collection("debts").document(cloudId).delete()
    }

    fun pushLoan(loanId: Long) {
        val uid = auth.currentUser?.uid ?: return
        scope.launch { pushLoanInternal(uid, loanId) }
    }

    private suspend fun pushLoanInternal(uid: String, loanId: Long) {
        val loan = db.loanDao().getById(loanId) ?: return
        val montos = db.loanAmountDao().getByLoan(loanId)
        if (montos.isEmpty()) return
        val payments = db.loanPaymentDao().getByLoan(loanId)

        val colRef = firestore.collection("users").document(uid).collection("loans")
        val existingCloudId = getLoanCloudId(loanId)
        val docRef = if (existingCloudId != null) colRef.document(existingCloudId) else colRef.document()
        if (existingCloudId == null) {
            saveLoanMapping(loanId, docRef.id)
        }

        val data = hashMapOf<String, Any?>(
            "nombre" to loan.nombre.take(150),
            "fechaLimite" to loan.fechaLimite,
            "tipoInteres" to loan.tipoInteres,
            "interesPorcentaje" to loan.interesPorcentaje,
            "interesMonto" to loan.interesMonto,
            "cantidadCuotas" to loan.cantidadCuotas,
            "fechaFinalizacion" to loan.fechaFinalizacion,
            "fechaCreacion" to loan.fechaCreacion,
            "montos" to montos.map { m ->
                hashMapOf(
                    "id" to m.id.toString(),
                    "descripcion" to m.descripcion.take(150),
                    "montoBase" to m.montoBase
                )
            },
            "movimientos" to payments.map { p ->
                hashMapOf(
                    "id" to p.id.toString(),
                    "monto" to p.monto,
                    "fecha" to p.fecha,
                    "nota" to p.nota.take(300)
                )
            }
        )
        docRef.set(data).await()
    }

    fun deleteLoan(loanId: Long) {
        val uid = auth.currentUser?.uid ?: return
        val cloudId = getLoanCloudId(loanId) ?: return
        removeLoanMapping(loanId, cloudId)
        firestore.collection("users").document(uid).collection("loans").document(cloudId).delete()
    }

    private fun getDebtCloudId(localId: Long): String? = syncPrefs.getString("debt_cloud_$localId", null)
    private fun getDebtLocalId(cloudId: String): Long? =
        syncPrefs.getLong("debt_local_$cloudId", -1L).takeIf { it > 0 }

    private fun saveDebtMapping(localId: Long, cloudId: String) {
        syncPrefs.edit()
            .putString("debt_cloud_$localId", cloudId)
            .putLong("debt_local_$cloudId", localId)
            .apply()
    }

    private fun removeDebtMapping(localId: Long, cloudId: String) {
        syncPrefs.edit()
            .remove("debt_cloud_$localId")
            .remove("debt_local_$cloudId")
            .apply()
    }

    private fun getLoanCloudId(localId: Long): String? = syncPrefs.getString("loan_cloud_$localId", null)
    private fun getLoanLocalId(cloudId: String): Long? =
        syncPrefs.getLong("loan_local_$cloudId", -1L).takeIf { it > 0 }

    private fun saveLoanMapping(localId: Long, cloudId: String) {
        syncPrefs.edit()
            .putString("loan_cloud_$localId", cloudId)
            .putLong("loan_local_$cloudId", localId)
            .apply()
    }

    private fun removeLoanMapping(localId: Long, cloudId: String) {
        syncPrefs.edit()
            .remove("loan_cloud_$localId")
            .remove("loan_local_$cloudId")
            .apply()
    }
}
