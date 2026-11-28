package com.example.inventariomovilti.remote

import com.example.inventariomovilti.BuildConfig

class RemoteRepository(
    private val auth: SupabaseApi = ApiFactory.auth(),
    private val backend: BackendApi = ApiFactory.backend(),
    private val externa: ExternaApi = ApiFactory.externa()
) {
    private var token: String? = null
    var perfil: Perfil? = null
        private set
    private fun bearer(): String = "Bearer " + (token ?: error("Debes iniciar sesión"))
    val conectado: Boolean get() = token != null

    suspend fun login(email: String, password: String): Perfil {
        val login = auth.login(BuildConfig.SUPABASE_KEY, LoginRequest(email, password))
        val accessToken = login.accessToken ?: error("No recibimos token de sesión")
        // No confiamos en ningún rol enviado desde la pantalla: se lee del servidor.
        val datos = auth.perfil(BuildConfig.SUPABASE_KEY, "Bearer $accessToken")
        val p = datos.firstOrNull() ?: error("El usuario no tiene perfil asignado")
        token = accessToken
        perfil = p
        return p
    }

    fun logout() { token = null; perfil = null }
    suspend fun productos() = backend.productos(bearer())
    suspend fun movimientos() = backend.movimientos(bearer())
    suspend fun crear(p: ProductoApi) = backend.crear(bearer(), p)
    suspend fun editar(id: Long, p: ProductoApi) = backend.editar(bearer(), id, p)
    suspend fun eliminar(id: Long) { val r = backend.eliminar(bearer(), id); if (!r.isSuccessful) error("HTTP ${r.code()}") }
    suspend fun movimiento(id: Long, tipo: String, cantidad: Int) {
        val r = backend.movimiento(bearer(), MovimientoRequest(id, tipo.lowercase(), cantidad))
        if (!r.isSuccessful) error("HTTP ${r.code()}")
    }
    suspend fun externos() = externa.posts()
}
