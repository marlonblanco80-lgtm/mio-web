package com.marlo.micuentas.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.marlo.micuentas.MiCuentasApp
import com.marlo.micuentas.R
import com.marlo.micuentas.ui.components.CampoFecha
import com.marlo.micuentas.ui.theme.AmbarFondo
import com.marlo.micuentas.ui.theme.AmbarOscuro
import com.marlo.micuentas.ui.theme.TextoSecundario
import com.marlo.micuentas.ui.theme.Verde
import com.marlo.micuentas.ui.theme.VerdeFondo
import com.marlo.micuentas.ui.theme.VerdeOscuro
import com.marlo.micuentas.util.Formatos
import java.io.File
import kotlinx.coroutines.launch

private const val URL_POLITICA_PRIVACIDAD = "https://micuentas-privacidad.web.app"
private const val URL_ELIMINAR_CUENTA = "https://micuentas-privacidad.web.app/eliminar-cuenta.html"

private fun Context.abrirUrl(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "No hay un navegador instalado", Toast.LENGTH_SHORT).show()
    }
}

private fun Context.abrirPoliticaDePrivacidad() = abrirUrl(URL_POLITICA_PRIVACIDAD)

private fun Context.abrirEliminacionDeCuenta() = abrirUrl(URL_ELIMINAR_CUENTA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVerMisDeudas: () -> Unit,
    onVerHistorial: () -> Unit,
    onVerMisPrestamos: () -> Unit,
    onVerHistorialPrestamos: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    val contexto = LocalContext.current
    val cloudSync = remember { (contexto.applicationContext as MiCuentasApp).repository.cloudSync }
    val cloudUser by cloudSync.currentUser.collectAsState()
    val cloudProfile by cloudSync.profileFlow.collectAsState()

    val prefsPerfil = contexto.getSharedPreferences("perfil", Context.MODE_PRIVATE)
    val prefsAjustes = contexto.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var fotoPath by rememberSaveable { mutableStateOf(prefsPerfil.getString("foto", null)) }
    var nombre by rememberSaveable { mutableStateOf(prefsPerfil.getString("nombre", "") ?: "") }
    var email by rememberSaveable { mutableStateOf(prefsPerfil.getString("email", "") ?: "") }
    var telefono by rememberSaveable { mutableStateOf(prefsPerfil.getString("telefono", "") ?: "") }
    var ciudad by rememberSaveable { mutableStateOf(prefsPerfil.getString("ciudad", "") ?: "") }
    var fechaNacimiento by rememberSaveable {
        mutableStateOf(prefsPerfil.getLong("fechaNacimiento", 0L).takeIf { it > 0 })
    }
    var notificaciones by rememberSaveable {
        mutableStateOf(prefsAjustes.getBoolean("notificaciones", true))
    }
    var mostrarEdicion by remember { mutableStateOf(false) }
    var mostrarAcercaDe by remember { mutableStateOf(false) }
    var mostrarEliminarCuenta by remember { mutableStateOf(false) }
    var eliminandoCuenta by remember { mutableStateOf(false) }
    var errorEliminar by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(cloudProfile) {
        val cp = cloudProfile ?: return@LaunchedEffect
        nombre = cp.nombre
        email = cp.email
        telefono = cp.telefono
        ciudad = cp.ciudad
        fechaNacimiento = cp.fechaNacimiento
        notificaciones = cp.notificaciones
    }

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(contexto.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(contexto, gso)
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnSuccessListener { authResult ->
                        authResult.user?.let { cloudSync.onSignedIn(it) }
                        Toast.makeText(contexto, "Cuenta de Google conectada", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(contexto, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
        } catch (e: ApiException) {
            if (e.statusCode != 12501) { // 12501 = user cancelled
                Toast.makeText(contexto, "Error Google Sign-In (${e.statusCode})", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Reautenticación con Google: Firebase exige un login reciente para borrar la cuenta.
    val reauthLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        eliminandoCuenta = false
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            val correoActual = FirebaseAuth.getInstance().currentUser?.email
            when {
                idToken == null -> {
                    errorEliminar = "No se pudo verificar tu identidad con Google."
                }
                correoActual != null && !account.email.equals(correoActual, ignoreCase = true) -> {
                    errorEliminar = "Ingresá con la misma cuenta de Google ($correoActual)."
                }
                else -> {
                    eliminandoCuenta = true
                    val credential = GoogleAuthProvider.getCredential(idToken, null)
                    scope.launch {
                        try {
                            cloudSync.eliminarCuenta(credential)
                            Toast.makeText(
                                contexto,
                                "Cuenta y datos eliminados",
                                Toast.LENGTH_LONG
                            ).show()
                            onSesionCerrada()
                        } catch (e: Exception) {
                            errorEliminar = "No se pudo eliminar la cuenta: ${e.message}"
                        } finally {
                            eliminandoCuenta = false
                        }
                    }
                }
            }
        } catch (e: ApiException) {
            if (e.statusCode != 12501) { // 12501 = el usuario canceló
                errorEliminar = "Error de Google (${e.statusCode})"
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bitmap = contexto.contentResolver.openInputStream(it)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
            if (bitmap != null) {
                val archivo = File(contexto.filesDir, "perfil_foto.jpg")
                archivo.outputStream().use { salida ->
                    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, salida)
                }
                prefsPerfil.edit().putString("foto", archivo.absolutePath).apply()
                fotoPath = archivo.absolutePath
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.fillMaxWidth(0.7f)) {
                Column(Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PerfilFoto(fotoPath, Modifier.size(56.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                nombre.ifBlank { "Mi perfil" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                email.ifBlank { "Sin correo" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundario
                            )
                        }
                    }
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = { Text("Editar perfil") },
                        icon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            mostrarEdicion = true
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Cambiar foto") },
                        icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            launcher.launch("image/*")
                        }
                    )
                    HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = TextoSecundario
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Recordatorios",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Avisos de deudas vencidas y por vencer",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundario
                            )
                        }
                        Switch(
                            checked = notificaciones,
                            onCheckedChange = { activado ->
                                notificaciones = activado
                                prefsAjustes.edit().putBoolean("notificaciones", activado).apply()
                                cloudSync.pushProfile(
                                    nombre = nombre,
                                    email = email,
                                    telefono = telefono,
                                    ciudad = ciudad,
                                    fechaNacimiento = fechaNacimiento,
                                    notificaciones = activado
                                )
                            }
                        )
                    }
                    HorizontalDivider()
                    if (cloudUser == null) {
                        NavigationDrawerItem(
                            label = { Text("Conectar con Google") },
                            icon = { Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = Verde) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                googleSignInLauncher.launch(googleSignInClient.signInIntent)
                            }
                        )
                    } else {
                        NavigationDrawerItem(
                            label = {
                                Column {
                                    Text("Sincronizado con Google", fontWeight = FontWeight.Medium)
                                    Text(
                                        cloudUser?.email.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextoSecundario
                                    )
                                }
                            },
                            icon = { Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = Verde) },
                            selected = false,
                            onClick = {}
                        )
                        NavigationDrawerItem(
                            label = { Text("Cerrar sesión Google", color = com.marlo.micuentas.ui.theme.RojoDeuda) },
                            icon = {
                                Icon(
                                    Icons.Outlined.Logout,
                                    contentDescription = null,
                                    tint = com.marlo.micuentas.ui.theme.RojoDeuda
                                )
                            },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                googleSignInClient.signOut()
                                cloudSync.signOut()
                                Toast.makeText(contexto, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                                onSesionCerrada()
                            }
                        )
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    "Eliminar mi cuenta",
                                    color = com.marlo.micuentas.ui.theme.RojoDeuda
                                )
                            },
                            icon = {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = com.marlo.micuentas.ui.theme.RojoDeuda
                                )
                            },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                mostrarEliminarCuenta = true
                            }
                        )
                    }
                    HorizontalDivider()
                    NavigationDrawerItem(
                        label = { Text("Acerca de") },
                        icon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            mostrarAcercaDe = true
                        }
                    )
                    NavigationDrawerItem(
                        label = { Text("Política de privacidad") },
                        icon = { Icon(Icons.Outlined.RequestQuote, contentDescription = null) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            contexto.abrirPoliticaDePrivacidad()
                        }
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mi Cuentas") },
                    actions = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Outlined.Menu, contentDescription = "Ajustes")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TarjetaPerfil(
                    fotoPath = fotoPath,
                    nombre = nombre,
                    email = email,
                    telefono = telefono,
                    ciudad = ciudad,
                    fechaNacimiento = fechaNacimiento
                )

                if (cloudUser == null) {
                    Card(
                        onClick = { googleSignInLauncher.launch(googleSignInClient.signInIntent) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = VerdeFondo,
                            contentColor = VerdeOscuro
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = VerdeOscuro)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Conectar con Google",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Sincronizá tus datos con la app web",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        TarjetaMenu(
                            onClick = onVerMisDeudas,
                            icono = Icons.Outlined.AccountBalanceWallet,
                            titulo = "Mis\ndeudas",
                            subtitulo = "Gestioná tus deudas",
                            colorFondo = VerdeFondo,
                            colorIcono = VerdeOscuro,
                            colorTexto = VerdeOscuro
                        )
                    }
                    item {
                        TarjetaMenu(
                            onClick = onVerMisPrestamos,
                            icono = Icons.Outlined.RequestQuote,
                            titulo = "Mis\npréstamos",
                            subtitulo = "Te deben",
                            colorFondo = Color(0xFFE3F2FD),
                            colorIcono = Color(0xFF1565C0),
                            colorTexto = Color(0xFF1565C0)
                        )
                    }
                    item {
                        TarjetaMenu(
                            onClick = onVerHistorial,
                            icono = Icons.Outlined.History,
                            titulo = "Historial\ndeudas",
                            subtitulo = "Pagadas",
                            colorFondo = AmbarFondo,
                            colorIcono = AmbarOscuro,
                            colorTexto = AmbarOscuro
                        )
                    }
                    item {
                        TarjetaMenu(
                            onClick = onVerHistorialPrestamos,
                            icono = Icons.Outlined.History,
                            titulo = "Historial\nganancias",
                            subtitulo = "Cobrados",
                            colorFondo = Color(0xFFF3E5F5),
                            colorIcono = Color(0xFF7B1FA2),
                            colorTexto = Color(0xFF7B1FA2)
                        )
                    }
                }
            }

            if (mostrarEdicion) {
                DialogoEditarPerfil(
                    nombre = nombre,
                    email = email,
                    telefono = telefono,
                    ciudad = ciudad,
                    fechaNacimiento = fechaNacimiento,
                    onGuardar = { nuevoNombre, nuevoEmail, nuevoTelefono, nuevaCiudad, nuevaFecha ->
                        prefsPerfil.edit()
                            .putString("nombre", nuevoNombre)
                            .putString("email", nuevoEmail)
                            .putString("telefono", nuevoTelefono)
                            .putString("ciudad", nuevaCiudad)
                            .putLong("fechaNacimiento", nuevaFecha ?: 0L)
                            .apply()
                        nombre = nuevoNombre
                        email = nuevoEmail
                        telefono = nuevoTelefono
                        ciudad = nuevaCiudad
                        fechaNacimiento = nuevaFecha
                        cloudSync.pushProfile(
                            nombre = nuevoNombre,
                            email = nuevoEmail,
                            telefono = nuevoTelefono,
                            ciudad = nuevaCiudad,
                            fechaNacimiento = nuevaFecha,
                            notificaciones = notificaciones
                        )
                        mostrarEdicion = false
                    },
                    onCancelar = { mostrarEdicion = false }
                )
            }

            if (mostrarAcercaDe) {
                DialogoAcercaDe(
                    onCerrar = { mostrarAcercaDe = false },
                    onVerPolitica = {
                        mostrarAcercaDe = false
                        contexto.abrirPoliticaDePrivacidad()
                    }
                )
            }

            if (mostrarEliminarCuenta) {
                AlertDialog(
                    onDismissRequest = { mostrarEliminarCuenta = false },
                    title = { Text("Eliminar mi cuenta") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Esta acción es permanente: se borrarán tu cuenta en Mi Cuentas, " +
                                    "tus deudas, préstamos, historiales y perfil, tanto en este " +
                                    "teléfono como en la nube. No se puede deshacer."
                            )
                            Text(
                                "Te pediremos confirmar tu identidad con Google antes de continuar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundario
                            )
                            TextButton(onClick = { contexto.abrirEliminacionDeCuenta() }) {
                                Text("Ver opciones en la web", color = Verde)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                mostrarEliminarCuenta = false
                                eliminandoCuenta = true
                                reauthLauncher.launch(googleSignInClient.signInIntent)
                            }
                        ) {
                            Text(
                                "Continuar",
                                color = com.marlo.micuentas.ui.theme.RojoDeuda,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarEliminarCuenta = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            if (eliminandoCuenta) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("Eliminando tu cuenta") },
                    text = { Text("Borrando tus datos del teléfono y de la nube. No cierres la app…") },
                    confirmButton = {}
                )
            }

            errorEliminar?.let { mensaje ->
                AlertDialog(
                    onDismissRequest = { errorEliminar = null },
                    title = { Text("No se pudo completar") },
                    text = { Text(mensaje) },
                    confirmButton = {
                        TextButton(onClick = { errorEliminar = null }) { Text("Aceptar") }
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaPerfil(
    fotoPath: String?,
    nombre: String,
    email: String,
    telefono: String,
    ciudad: String,
    fechaNacimiento: Long?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PerfilFoto(fotoPath, Modifier.size(96.dp))
                Spacer(Modifier.width(20.dp))
                Column {
                    Text(
                        nombre.ifBlank { "Mi perfil" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        email.ifBlank { "Sin correo electrónico" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            DatoPerfil(Icons.Outlined.Email, "Correo", email.ifBlank { "—" })
            DatoPerfil(Icons.Outlined.Phone, "Teléfono", telefono.ifBlank { "—" })
            DatoPerfil(Icons.Outlined.Place, "Ciudad", ciudad.ifBlank { "—" })
            DatoPerfil(
                Icons.Outlined.Cake,
                "Fecha de nacimiento",
                fechaNacimiento?.let { Formatos.fecha(it) } ?: "—"
            )
        }
    }
}

@Composable
private fun DatoPerfil(icono: androidx.compose.ui.graphics.vector.ImageVector, etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = Verde,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            "$etiqueta: ",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )
        Text(
            valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DialogoEditarPerfil(
    nombre: String,
    email: String,
    telefono: String,
    ciudad: String,
    fechaNacimiento: Long?,
    onGuardar: (String, String, String, String, Long?) -> Unit,
    onCancelar: () -> Unit
) {
    var nuevoNombre by rememberSaveable { mutableStateOf(nombre) }
    var nuevoEmail by rememberSaveable { mutableStateOf(email) }
    var nuevoTelefono by rememberSaveable { mutableStateOf(telefono) }
    var nuevaCiudad by rememberSaveable { mutableStateOf(ciudad) }
    var nuevaFecha by rememberSaveable { mutableStateOf(fechaNacimiento) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nuevoNombre,
                    onValueChange = { nuevoNombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevoEmail,
                    onValueChange = { nuevoEmail = it },
                    label = { Text("Correo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevoTelefono,
                    onValueChange = { nuevoTelefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nuevaCiudad,
                    onValueChange = { nuevaCiudad = it },
                    label = { Text("Ciudad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoFecha(
                    valor = nuevaFecha,
                    onSeleccionar = { nuevaFecha = it },
                    etiqueta = "Fecha de nacimiento"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onGuardar(
                        nuevoNombre.trim(),
                        nuevoEmail.trim(),
                        nuevoTelefono.trim(),
                        nuevaCiudad.trim(),
                        nuevaFecha
                    )
                }
            ) {
                Text("Guardar", color = Verde, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
private fun DialogoAcercaDe(onCerrar: () -> Unit, onVerPolitica: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Acerca de Mi Cuentas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Versión 1.7")
                Text(
                    "App para llevar el control de tus deudas: montos, intereses, " +
                        "cuotas, abonos y recordatorios.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
                TextButton(onClick = onVerPolitica) {
                    Text("Ver política de privacidad", color = Verde)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cerrar") }
        }
    )
}

@Composable
private fun PerfilFoto(fotoPath: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(fotoPath) {
        val archivo = fotoPath?.let { File(it) }
        if (archivo?.exists() == true) {
            BitmapFactory.decodeFile(archivo.absolutePath)
        } else {
            null
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto de perfil",
            modifier = modifier
                .clip(CircleShape)
                .border(2.dp, Verde, CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(VerdeFondo)
                .border(2.dp, Verde, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Person,
                contentDescription = "Foto de perfil",
                tint = VerdeOscuro,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
private fun TarjetaMenu(
    onClick: () -> Unit,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    subtitulo: String,
    colorFondo: Color,
    colorIcono: Color,
    colorTexto: Color
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(
            containerColor = colorFondo,
            contentColor = colorTexto
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icono,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = colorIcono
            )
            Spacer(Modifier.height(12.dp))
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
        }
    }
}
