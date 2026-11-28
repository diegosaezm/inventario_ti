package com.example.inventariomovilti.remote

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventariomovilti.BuildConfig

@Composable
fun RemoteApp(onLocal: () -> Unit, vm: RemoteViewModel = viewModel()) {
    val s by vm.estado.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(0) }
    var editando by remember { mutableStateOf<ProductoApi?>(null) }
    var nuevo by remember { mutableStateOf(false) }
    var movimiento by remember { mutableStateOf<ProductoApi?>(null) }
    var eliminar by remember { mutableStateOf<ProductoApi?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Inventario TI · API REST", style = MaterialTheme.typography.headlineSmall)
        if (BuildConfig.SUPABASE_URL.isBlank() || BuildConfig.SUPABASE_KEY.isBlank()) {
            Text("Configura SUPABASE_URL y SUPABASE_PUBLISHABLE_KEY en local.properties", color = MaterialTheme.colorScheme.error)
        }
        if (s.perfil == null) {
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Button(onClick = { vm.login(email.trim(), password) }, enabled = !s.cargando) { Text("Iniciar sesión") }
            TextButton(onClick = onLocal) { Text("Ver versión local (Room)") }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${s.perfil!!.nombre} · ${s.perfil!!.rol}")
                TextButton(onClick = vm::logout) { Text("Salir") }
            }
            Row {
                listOf("Productos", "Historial").forEachIndexed { i, title ->
                    FilterChip(selected = tab == i, onClick = {
                        tab = i

                    }, label = { Text(title) })
                    Spacer(Modifier.width(5.dp))
                }
            }
            if (tab == 0) {
                Row {
                    Button(onClick = vm::recargar, enabled = !s.cargando) { Text("Actualizar") }
                    if (s.perfil?.rol == "administrador") {
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { nuevo = true }) { Text("Crear producto") }
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(s.productos, key = { it.id }) { p ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(p.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("${p.categoria} · Stock ${p.stock} · Mín. ${p.stockMinimo}")
                                if (p.stock <= p.stockMinimo) Text("Stock bajo", color = MaterialTheme.colorScheme.error)
                                Row {
                                    TextButton(onClick = { movimiento = p }) { Text("Movimiento") }
                                    if (s.perfil?.rol == "administrador") {
                                        TextButton(onClick = { editando = p }) { Text("Editar") }
                                        TextButton(onClick = { eliminar = p }) { Text("Eliminar") }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (tab == 1) {
                LazyColumn {
                    items(s.movimientos, key = { it.id }) { m ->
                        Text("${m.tipo.uppercase()} · ${m.cantidad} unidades · Producto #${m.producto_id} · ${m.created_at ?: ""}", modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
        if (s.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        s.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
    }
    if (nuevo || editando != null) {
        FormularioRemoto(editando, { nuevo = false; editando = null }) { nombre, cat, stock, minimo ->
            val anterior = editando
            if (anterior == null) vm.crear(nombre, cat, stock, minimo)
            else vm.editar(anterior, nombre, cat, stock, minimo)
            nuevo = false; editando = null
        }
    }
    movimiento?.let { p ->
        var tipo by remember(p.id) { mutableStateOf("entrada") }
        var cantidad by remember(p.id) { mutableStateOf("1") }
        AlertDialog(onDismissRequest = { movimiento = null }, title = { Text("Movimiento · ${p.nombre}") },
            text = { Column {
                Row {
                    listOf("entrada", "salida").forEach { t ->
                        FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(cantidad, { cantidad = it }, label = { Text("Cantidad") })
            } }, confirmButton = {
                TextButton(onClick = { cantidad.toIntOrNull()?.let { vm.movimiento(p.id, tipo, it) }; movimiento = null }) { Text("Guardar") }
            }, dismissButton = { TextButton(onClick = { movimiento = null }) { Text("Cancelar") } })
    }
    eliminar?.let { p -> AlertDialog(onDismissRequest = { eliminar = null }, title = { Text("Eliminar ${p.nombre}?") },
        text = { Text("Los productos con historial relacionado no se pueden borrar físicamente.") },
        confirmButton = { TextButton(onClick = { vm.eliminar(p.id); eliminar = null }) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { eliminar = null }) { Text("Cancelar") } }) }
}

@Composable
private fun FormularioRemoto(p: ProductoApi?, cancelar: () -> Unit, guardar: (String, String, Int, Int) -> Unit) {
    var nombre by remember(p) { mutableStateOf(p?.nombre ?: "") }
    var categoria by remember(p) { mutableStateOf(p?.categoria ?: "") }
    var stock by remember(p) { mutableStateOf(p?.stock?.toString() ?: "0") }
    var minimo by remember(p) { mutableStateOf(p?.stockMinimo?.toString() ?: "0") }
    AlertDialog(onDismissRequest = cancelar, title = { Text(if (p == null) "Nuevo producto" else "Editar producto") },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") })
            OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoría") })
            OutlinedTextField(stock, { stock = it }, label = { Text("Stock") })
            OutlinedTextField(minimo, { minimo = it }, label = { Text("Mínimo") })
        } }, confirmButton = { TextButton(enabled = nombre.isNotBlank() && categoria.isNotBlank() && stock.toIntOrNull()?.let { it >= 0 } == true && minimo.toIntOrNull()?.let { it >= 0 } == true,
            onClick = { guardar(nombre.trim(), categoria.trim(), stock.toInt(), minimo.toInt()) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } })
}
