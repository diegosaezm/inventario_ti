package com.example.inventariomovilti.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RemoteViewModel : ViewModel() {
    private val repo = RemoteRepository()
    data class Estado(
        val cargando: Boolean = false, val error: String? = null,
        val perfil: Perfil? = null, val productos: List<ProductoApi> = emptyList(),
        val movimientos: List<MovimientoApi> = emptyList(),
        val externos: List<PostExterno> = emptyList(), val mensaje: String? = null
    )
    private val _estado = MutableStateFlow(Estado())
    val estado = _estado.asStateFlow()
    private fun ejecutar(accion: suspend () -> Unit) = viewModelScope.launch {
        _estado.value = _estado.value.copy(cargando = true, error = null, mensaje = null)
        try { accion() }
        catch (e: Exception) {
            _estado.value = _estado.value.copy(error = when(e) {
                is HttpException -> "Error HTTP ${e.code()}: ${e.response()?.errorBody()?.string()?.take(180)}"

                is IOException -> "Error: ${e.javaClass.simpleName}: ${e.message}"

                else -> e.message ?: "Error inesperado"
            })
        } finally { _estado.value = _estado.value.copy(cargando = false) }
    }
    fun login(email: String, password: String) = ejecutar {
        val p = repo.login(email, password)
        _estado.value = _estado.value.copy(perfil = p)
        cargarTodoInterno()
    }
    fun logout() { repo.logout(); _estado.value = Estado() }
    private suspend fun cargarTodoInterno() {
        val productos = repo.productos()
        val movimientos = repo.movimientos()
        _estado.value = _estado.value.copy(productos = productos, movimientos = movimientos)
    }
    fun recargar() = ejecutar { cargarTodoInterno() }
    fun crear(nombre: String, categoria: String, stock: Int, minimo: Int) = ejecutar {
        validar(nombre, categoria, stock, minimo)
        repo.crear(ProductoApi(nombre = nombre, categoria = categoria, stock = stock, stockMinimo = minimo))
        cargarTodoInterno()
        _estado.value = _estado.value.copy(mensaje = "Producto creado")
    }
    fun editar(p: ProductoApi, nombre: String, categoria: String, stock: Int, minimo: Int) = ejecutar {
        validar(nombre, categoria, stock, minimo)
        repo.editar(p.id, p.copy(nombre = nombre, categoria = categoria, stock = stock, stockMinimo = minimo))
        cargarTodoInterno()
        _estado.value = _estado.value.copy(mensaje = "Producto actualizado")
    }
    fun eliminar(id: Long) = ejecutar { repo.eliminar(id); cargarTodoInterno(); _estado.value = _estado.value.copy(mensaje = "Producto eliminado") }
    fun movimiento(id: Long, tipo: String, cantidad: Int) = ejecutar {
        require(cantidad > 0) { "La cantidad debe ser mayor que cero" }
        repo.movimiento(id, tipo, cantidad)
        cargarTodoInterno()
        _estado.value = _estado.value.copy(mensaje = "Movimiento registrado")
    }
    fun cargarExterna() = ejecutar { _estado.value = _estado.value.copy(externos = repo.externos()) }
    companion object {
        fun validar(nombre: String, categoria: String, stock: Int, minimo: Int) {
            require(nombre.isNotBlank() && categoria.isNotBlank()) { "Nombre y categoría obligatorios" }
            require(stock >= 0 && minimo >= 0) { "Stock y mínimo deben ser positivos o cero" }
        }
    }
}
