package com.example.pausavisual

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val lanzadorPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* resultado manejado por chequeo */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        UtilidadesNotificacion.asegurarCanal(this)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {

                    var permisoConcedido by remember { mutableStateOf(tienePermisoNotificaciones()) }

                    // Pedir permiso al entrar (solo si hace falta)
                    LaunchedEffect(Unit) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permisoConcedido) {
                            lanzadorPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    LaunchedEffect(permisoConcedido) {
                        permisoConcedido = tienePermisoNotificaciones()
                    }

                    PantallaPausaVisual(
                        permisoNotificacionesConcedido = permisoConcedido,
                        alPedirPermiso = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                lanzadorPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        alAbrirAjustes = { abrirAjustesApp() }
                    )
                }
            }
        }
    }

    private fun tienePermisoNotificaciones(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun abrirAjustesApp() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
}

@Composable
fun PantallaPausaVisual(
    permisoNotificacionesConcedido: Boolean,
    alPedirPermiso: () -> Unit,
    alAbrirAjustes: () -> Unit
) {
    val contexto = LocalContext.current
    var modoActual by remember { mutableStateOf("Ninguno") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PausaVisual 👀", style = MaterialTheme.typography.headlineMedium)

        Text(
            "Recordatorios para descansar la vista.\n" +
                    "Modo real: minimo 15 min.\n" +
                    "Modo demo: 1 min (reprogramacion).",
            style = MaterialTheme.typography.bodyMedium
        )

        if (!permisoNotificacionesConcedido) {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Notificaciones desactivadas", style = MaterialTheme.typography.titleMedium)
                    Text("Sin permiso Android no mostrara ningun recordatorio.")

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = alPedirPermiso) { Text("Pedir permiso") }
                        OutlinedButton(onClick = alAbrirAjustes) { Text("Abrir ajustes") }
                    }

                    Text(
                        "Nota: si ya negaste el permiso varias veces, Android puede no volver a mostrar el popup.\n" +
                                "En ese caso tienes que activarlo en Ajustes.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            ControlesWorkManager(
                modoActual = modoActual,
                alCambiarModo = { modoActual = it },
                iniciarPeriodico = { ProgramadorTareas.iniciarPeriodico(contexto, 15) },
                detenerPeriodico = { ProgramadorTareas.detenerPeriodico(contexto) },
                iniciarDemo = { ProgramadorTareas.iniciarDemoRapida(contexto, 1) },
                detenerDemo = { ProgramadorTareas.detenerDemoRapida(contexto) }
            )
        } else {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Notificaciones activas", style = MaterialTheme.typography.titleMedium)

                    Button(onClick = {
                        UtilidadesNotificacion.mostrarNotificacion(
                            contexto = contexto,
                            titulo = "Prueba inmediata",
                            mensaje = "Si ves esto, las notificaciones funcionan"
                        )
                    }) { Text("Probar notificacion ahora") }

                    Divider()

                    Text("Estado: $modoActual", style = MaterialTheme.typography.titleMedium)
                }
            }

            ControlesWorkManager(
                modoActual = modoActual,
                alCambiarModo = { modoActual = it },
                iniciarPeriodico = { ProgramadorTareas.iniciarPeriodico(contexto, 15) },
                detenerPeriodico = { ProgramadorTareas.detenerPeriodico(contexto) },
                iniciarDemo = { ProgramadorTareas.iniciarDemoRapida(contexto, 1) },
                detenerDemo = { ProgramadorTareas.detenerDemoRapida(contexto) }
            )
        }
    }
}

@Composable
private fun ControlesWorkManager(
    modoActual: String,
    alCambiarModo: (String) -> Unit,
    iniciarPeriodico: () -> Unit,
    detenerPeriodico: () -> Unit,
    iniciarDemo: () -> Unit,
    detenerDemo: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = {
                iniciarPeriodico()
                alCambiarModo("Periodico (15 min)")
            }) { Text("Iniciar periodico (15 min)") }

            OutlinedButton(onClick = {
                detenerPeriodico()
                if (modoActual.startsWith("Periodico")) alCambiarModo("Ninguno")
            }) { Text("Detener periodico") }

            Divider()

            Button(onClick = {
                iniciarDemo()
                alCambiarModo("Demo rapida (1 min)")
            }) { Text("Iniciar demo rapida (1 min)") }

            OutlinedButton(onClick = {
                detenerDemo()
                if (modoActual.startsWith("Demo")) alCambiarModo("Ninguno")
            }) { Text("Detener demo rapida") }
        }
    }
}
